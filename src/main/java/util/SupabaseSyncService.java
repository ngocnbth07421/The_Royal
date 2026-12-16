package util;

import org.hibernate.Session;

import javax.sql.DataSource;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Periodically mirrors SQL Server's dbo tables into Supabase PostgreSQL. */
public final class SupabaseSyncService {
    private static final int BATCH_SIZE = 500;
    private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        ClassLoader appClassLoader = SupabaseSyncService.class.getClassLoader();
        Thread thread = new Thread(r, "the-royal-supabase-sync");
        thread.setContextClassLoader(appClassLoader);
        thread.setDaemon(true);
        return thread;
    });
    private static volatile boolean started;
    private static volatile boolean firstSuccessLogged;

    private SupabaseSyncService() { }

    public static synchronized void start() {
        if (started || !SupabaseDataSource.isConfigured()) return;
        started = true;
        EXECUTOR.scheduleWithFixedDelay(SupabaseSyncService::syncSafely, 0, 10, TimeUnit.SECONDS);
    }

    public static synchronized void shutdown() {
        if (!started) return;
        started = false;
        EXECUTOR.shutdownNow();
    }

    private static void syncSafely() {
        try {
            SyncResult result;
            try (Session session = HibernateConfig.getFACTORY().openSession()) {
                result = session.doReturningWork(SupabaseSyncService::mirrorSnapshot);
            }
            if (!firstSuccessLogged) {
                firstSuccessLogged = true;
                System.out.println("[Supabase sync] Đồng bộ lần đầu thành công: "
                        + result.tables() + " bảng, " + result.rows() + " dòng. "
                        + "SQL Server vẫn là database chính.");
            }
        } catch (Exception e) {
            System.err.println("[Supabase sync] Chưa đồng bộ được dữ liệu. Kiểm tra kết nối SQL Server/Supabase và quyền tạo bảng trong schema public.");
            System.err.println("[Supabase sync] Nguyên nhân: " + safeErrorSummary(e));
            saveFailure(e);
        }
    }

    private static String safeErrorSummary(Throwable error) {
        StringBuilder summary = new StringBuilder();
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = error;
        String password = System.getenv("SUPABASE_DB_PASSWORD");
        int depth = 0;
        while (current != null && depth++ < 8 && seen.add(current)) {
            if (!summary.isEmpty()) summary.append(" <- ");
            summary.append(current.getClass().getSimpleName());
            if (current instanceof SQLException sql && sql.getSQLState() != null) {
                summary.append(" [SQLState ").append(sql.getSQLState()).append("]");
            }
            String message = current.getMessage();
            if (message != null && !message.isBlank()) {
                message = message.replaceAll("(?i)(password\\s*[=:]\\s*)[^\\s;,]+", "$1[REDACTED]");
                if (password != null && !password.isEmpty()) message = message.replace(password, "[REDACTED]");
                summary.append(": ").append(message);
            }
            current = current.getCause();
        }
        return summary.toString();
    }

    private static SyncResult mirrorSnapshot(Connection source) throws SQLException {
        List<TablePlan> tables = readTablePlans(source);
        DataSource targetDataSource = SupabaseDataSource.getDataSource();
        try (Connection target = targetDataSource.getConnection()) {
            target.setAutoCommit(false);
            try {
                ensureStatusTable(target);
                try (Statement statement = target.createStatement()) {
                    statement.execute("DROP TABLE IF EXISTS public.giao_dich_quy");
                    statement.execute("DROP TABLE IF EXISTS public.tai_khoan_tai_chinh");
                    statement.execute("DROP TABLE IF EXISTS public.hoa_don");
                }
                for (TablePlan table : tables) ensureMirrorTable(target, table);

                try (Statement statement = target.createStatement()) {
                    for (TablePlan table : tables) {
                        statement.execute("TRUNCATE TABLE public." + quotePg(table.name));
                    }
                }

                long rowCount = 0;
                for (TablePlan table : tables) rowCount += copyTable(source, target, table);
                updateStatus(target, tables.size(), rowCount, null);
                target.commit();
                return new SyncResult(tables.size(), rowCount);
            } catch (Exception e) {
                target.rollback();
                if (e instanceof SQLException sqlException) throw sqlException;
                throw new SQLException("Supabase mirror failed", e);
            }
        }
    }

    private static List<TablePlan> readTablePlans(Connection source) throws SQLException {
        DatabaseMetaData metadata = source.getMetaData();
        List<TablePlan> plans = new ArrayList<>();
        try (ResultSet tableRows = metadata.getTables(source.getCatalog(), "dbo", "%", new String[]{"TABLE"})) {
            while (tableRows.next()) {
                String tableName = tableRows.getString("TABLE_NAME");
                TablePlan plan = new TablePlan(tableName);
                Map<Short, String> keys = new TreeMap<>();
                try (ResultSet keyRows = metadata.getPrimaryKeys(source.getCatalog(), "dbo", tableName)) {
                    while (keyRows.next()) keys.put(keyRows.getShort("KEY_SEQ"), keyRows.getString("COLUMN_NAME"));
                }
                plan.primaryKeys.addAll(keys.values());

                try (ResultSet columns = metadata.getColumns(source.getCatalog(), "dbo", tableName, "%")) {
                    while (columns.next()) {
                        String columnName = columns.getString("COLUMN_NAME");
                        String typeName = columns.getString("TYPE_NAME");
                        String generated = safeGetString(columns, "IS_GENERATEDCOLUMN");
                        if ("YES".equalsIgnoreCase(generated) || "timestamp".equalsIgnoreCase(typeName)
                                || "rowversion".equalsIgnoreCase(typeName)) continue;
                        if (tableName.equalsIgnoreCase("nguoi_dung") && columnName.equalsIgnoreCase("mat_khau")) continue;
                        int jdbcType = columns.getInt("DATA_TYPE");
                        int size = columns.getInt("COLUMN_SIZE");
                        int scale = columns.getInt("DECIMAL_DIGITS");
                        boolean nullable = columns.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls;
                        plan.columns.add(new ColumnPlan(columnName, postgresType(jdbcType, typeName, size, scale), nullable));
                    }
                }
                if (!plan.columns.isEmpty()) plans.add(plan);
            }
        }
        plans.sort(Comparator.comparing(table -> table.name.toLowerCase(Locale.ROOT)));
        return plans;
    }

    private static String safeGetString(ResultSet rs, String column) {
        try { return rs.getString(column); } catch (SQLException ignored) { return null; }
    }

    private static String postgresType(int jdbcType, String typeName, int size, int scale) {
        if ("uniqueidentifier".equalsIgnoreCase(typeName)) return "UUID";
        if ("xml".equalsIgnoreCase(typeName) || "sql_variant".equalsIgnoreCase(typeName)) return "TEXT";
        return switch (jdbcType) {
            case Types.BIT, Types.BOOLEAN -> "BOOLEAN";
            case Types.TINYINT, Types.SMALLINT -> "SMALLINT";
            case Types.INTEGER -> "INTEGER";
            case Types.BIGINT -> "BIGINT";
            case Types.NUMERIC, Types.DECIMAL -> "NUMERIC(" + Math.max(1, Math.min(size, 1000)) + "," + Math.max(0, Math.min(scale, 1000)) + ")";
            case Types.REAL -> "REAL";
            case Types.FLOAT, Types.DOUBLE -> "DOUBLE PRECISION";
            case Types.DATE -> "DATE";
            case Types.TIME, Types.TIME_WITH_TIMEZONE -> "TIME";
            case Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE -> "TIMESTAMP WITH TIME ZONE";
            case Types.BINARY, Types.VARBINARY, Types.LONGVARBINARY, Types.BLOB -> "BYTEA";
            default -> "TEXT";
        };
    }

    private static void ensureMirrorTable(Connection target, TablePlan table) throws SQLException {
        List<String> definitions = new ArrayList<>();
        for (ColumnPlan column : table.columns) {
            definitions.add(quotePg(column.name) + " " + column.type + (column.nullable ? "" : " NOT NULL"));
        }
        table.primaryKeys.removeIf(key -> table.columns.stream()
                .noneMatch(column -> column.name.equalsIgnoreCase(key)));
        if (!table.primaryKeys.isEmpty()) {
            definitions.add("PRIMARY KEY (" + String.join(", ", table.primaryKeys.stream().map(SupabaseSyncService::quotePg).toList()) + ")");
        }
        String create = "CREATE TABLE IF NOT EXISTS public." + quotePg(table.name)
                + " (" + String.join(", ", definitions) + ")";
        try (Statement statement = target.createStatement()) {
            statement.execute(create);
            for (ColumnPlan column : table.columns) {
                statement.execute("ALTER TABLE public." + quotePg(table.name) + " ADD COLUMN IF NOT EXISTS "
                        + quotePg(column.name) + " " + column.type);
                if (column.nullable) {
                    statement.execute("ALTER TABLE public." + quotePg(table.name) + " ALTER COLUMN "
                            + quotePg(column.name) + " DROP NOT NULL");
                }
            }
        }
        makeUnmappedColumnsNullable(target, table);
    }

    /** Make any removed/legacy columns on the Supabase mirror nullable so inserts never violate old NOT NULL constraints. */
    private static void makeUnmappedColumnsNullable(Connection target, TablePlan table) throws SQLException {
        java.util.Set<String> activeColumns = new java.util.HashSet<>();
        for (ColumnPlan col : table.columns) activeColumns.add(col.name.toLowerCase(Locale.ROOT));
        DatabaseMetaData metadata = target.getMetaData();
        try (ResultSet columns = metadata.getColumns(target.getCatalog(), "public", table.name, "%")) {
            while (columns.next()) {
                String name = columns.getString("COLUMN_NAME");
                if (name == null || activeColumns.contains(name.toLowerCase(Locale.ROOT))) continue;
                if (columns.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls) continue;
                try (Statement statement = target.createStatement()) {
                    statement.execute("ALTER TABLE public." + quotePg(table.name) + " ALTER COLUMN "
                            + quotePg(name) + " DROP NOT NULL");
                }
            }
        }
    }

    private static long copyTable(Connection source, Connection target, TablePlan table) throws SQLException {
        String columnList = String.join(", ", table.columns.stream().map(column -> quoteSqlServer(column.name)).toList());
        String targetColumns = String.join(", ", table.columns.stream().map(column -> quotePg(column.name)).toList());
        String placeholders = String.join(", ", Collections.nCopies(table.columns.size(), "?"));
        String selectSql = "SELECT " + columnList + " FROM [dbo]." + quoteSqlServer(table.name);
        String insertSql = "INSERT INTO public." + quotePg(table.name) + " (" + targetColumns + ") VALUES (" + placeholders + ")";
        long rows = 0;
        try (Statement read = source.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
            read.setFetchSize(BATCH_SIZE);
            try (ResultSet result = read.executeQuery(selectSql);
                 PreparedStatement insert = target.prepareStatement(insertSql)) {
                while (result.next()) {
                    for (int i = 0; i < table.columns.size(); i++) {
                        Object value = result.getObject(table.columns.get(i).name);
                        if (value != null && "UUID".equals(table.columns.get(i).type) && !(value instanceof UUID)) {
                            value = UUID.fromString(value.toString());
                        } else if (value != null && value.getClass().getName().startsWith("com.microsoft.sqlserver.jdbc.SQLServerSQLXML")) {
                            value = result.getString(table.columns.get(i).name);
                        } else if (value != null && !(value instanceof String || value instanceof Number || value instanceof Boolean
                                || value instanceof byte[] || value instanceof java.util.Date || value instanceof java.time.temporal.TemporalAccessor
                                || value instanceof UUID)) {
                            value = value.toString();
                        }
                        insert.setObject(i + 1, value);
                    }
                    insert.addBatch();
                    if (++rows % BATCH_SIZE == 0) insert.executeBatch();
                }
                if (rows % BATCH_SIZE != 0) insert.executeBatch();
            }
        }
        return rows;
    }

    private static void ensureStatusTable(Connection target) throws SQLException {
        try (Statement statement = target.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS public.the_royal_sync_status (
                      sync_id INTEGER PRIMARY KEY,
                      last_success TIMESTAMP WITH TIME ZONE,
                      synced_tables INTEGER NOT NULL DEFAULT 0,
                      synced_rows BIGINT NOT NULL DEFAULT 0,
                      last_error TEXT
                    )
                    """);
        }
    }

    private static void updateStatus(Connection target, int tableCount, long rowCount, String error) throws SQLException {
        try (PreparedStatement status = target.prepareStatement("""
                INSERT INTO public.the_royal_sync_status(sync_id, last_success, synced_tables, synced_rows, last_error)
                VALUES (1, ?, ?, ?, ?)
                ON CONFLICT (sync_id) DO UPDATE SET last_success = EXCLUDED.last_success,
                  synced_tables = EXCLUDED.synced_tables, synced_rows = EXCLUDED.synced_rows, last_error = EXCLUDED.last_error
                """)) {
            status.setObject(1, error == null ? OffsetDateTime.now() : null);
            status.setInt(2, tableCount);
            status.setLong(3, rowCount);
            status.setString(4, error);
            status.executeUpdate();
        }
    }

    private static void saveFailure(Exception error) {
        if (!SupabaseDataSource.isConfigured() || isConnectionUnavailable(error)) return;
        try (Connection target = SupabaseDataSource.getDataSource().getConnection()) {
            target.setAutoCommit(false);
            ensureStatusTable(target);
            try (PreparedStatement status = target.prepareStatement("""
                    INSERT INTO public.the_royal_sync_status(sync_id, last_error)
                    VALUES (1, ?)
                    ON CONFLICT (sync_id) DO UPDATE SET last_error = EXCLUDED.last_error
                    """)) {
                String message = safeErrorSummary(error);
                status.setString(1, message.length() > 2000 ? message.substring(0, 2000) : message);
                status.executeUpdate();
            }
            target.commit();
        } catch (Exception statusError) {
            System.err.println("[Supabase sync] Không ghi được trạng thái đồng bộ: " + safeErrorSummary(statusError));
        }
    }

    private static boolean isConnectionUnavailable(Throwable error) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = error; current != null && seen.add(current); current = current.getCause()) {
            if (current instanceof SQLTransientConnectionException) return true;
            if (current instanceof SQLException sql) {
                String state = sql.getSQLState();
                if (state != null && state.startsWith("08")) return true;
                for (SQLException next = sql.getNextException(); next != null && seen.add(next); next = next.getNextException()) {
                    if (next instanceof SQLTransientConnectionException) return true;
                    String nextState = next.getSQLState();
                    if (nextState != null && nextState.startsWith("08")) return true;
                }
            }
        }
        return false;
    }

    private static String quotePg(String identifier) { return "\"" + identifier.replace("\"", "\"\"") + "\""; }
    private static String quoteSqlServer(String identifier) { return "[" + identifier.replace("]", "]]" ) + "]"; }

    private static final class TablePlan {
        private final String name;
        private final List<ColumnPlan> columns = new ArrayList<>();
        private final List<String> primaryKeys = new ArrayList<>();
        private TablePlan(String name) { this.name = name; }
    }

    private record ColumnPlan(String name, String type, boolean nullable) { }
    private record SyncResult(int tables, long rows) { }
}
