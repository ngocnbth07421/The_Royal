package util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/**
 * Optional PostgreSQL datasource for Supabase. The application continues to use
 * HibernateConfig (SQL Server) as its primary database unless a feature
 * explicitly asks for this datasource.
 */
public final class SupabaseDataSource {
    private static volatile HikariDataSource dataSource;

    private SupabaseDataSource() {
    }

    public static boolean isConfigured() {
        return hasValue("SUPABASE_DB_URL")
                && hasValue("SUPABASE_DB_USER")
                && hasValue("SUPABASE_DB_PASSWORD");
    }

    public static DataSource getDataSource() {
        HikariDataSource current = dataSource;
        if (current == null) {
            synchronized (SupabaseDataSource.class) {
                current = dataSource;
                if (current == null) {
                    current = createDataSource();
                    dataSource = current;
                }
            }
        }
        return current;
    }

    public static synchronized void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }

    private static HikariDataSource createDataSource() {
        String jdbcUrl = System.getenv("SUPABASE_DB_URL");
        String username = System.getenv("SUPABASE_DB_USER");
        String password = System.getenv("SUPABASE_DB_PASSWORD");
        if (isBlank(jdbcUrl) || isBlank(username) || isBlank(password)) {
            throw new IllegalStateException("Supabase chưa được cấu hình. Cần đặt SUPABASE_DB_URL, SUPABASE_DB_USER và SUPABASE_DB_PASSWORD trong môi trường chạy ứng dụng.");
        }
        if (!jdbcUrl.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("SUPABASE_DB_URL phải là JDBC URL PostgreSQL (jdbc:postgresql://...).");
        }

        HikariConfig config = new HikariConfig();
        config.setPoolName("TheRoyal-Supabase-Optional");
        config.setDriverClassName("org.postgresql.Driver");
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        // The scheduled snapshot sync is single-threaded and uses one target connection.
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(0);
        config.setConnectionTimeout(15_000);
        config.setIdleTimeout(300_000);
        config.setMaxLifetime(1_200_000);
        return new HikariDataSource(config);
    }

    private static boolean hasValue(String key) {
        return !isBlank(System.getenv(key));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
