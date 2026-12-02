# SQL Server → Supabase mirror

SQL Server remains the application's primary database. When all three Supabase environment variables are configured for Tomcat, the application copies the SQL Server `dbo` tables to Supabase's `public` schema on a 10-second polling interval. A successful pass refreshes the snapshot in one PostgreSQL transaction, so the tables show the latest committed SQL Server data after the pass finishes.

## Configure Tomcat

In IntelliJ **Run/Debug Configurations → Tomcat Server → Startup/Connection → Environment Variables**, add three separate rows. Put only the variable name in the **Name** column and its value in the **Value** column:

| Name | Value |
| --- | --- |
| `SUPABASE_DB_URL` | `jdbc:postgresql://<host>:<port>/postgres?sslmode=require` |
| `SUPABASE_DB_USER` | Database user shown by Supabase **Connect** |
| `SUPABASE_DB_PASSWORD` | Database password from Supabase **Connect** or database settings |

Use the JDBC connection details displayed by the project's Supabase **Connect** panel. Do not use the project ID as a host or put `NAME=value` in the Name column. Keep the password in the local Tomcat run configuration or a secret manager; do not commit it to this repository. Restart Tomcat after setting the variables.

## Verify the mirror

The first pass creates the mirror tables automatically under Supabase **Database → Tables → public**. The `the_royal_sync_status` table records the last successful time, table count, row count, and most recent error. Data changes normally appear within 10 seconds after SQL Server commits them.

The mirror is one-way: Supabase is a read/inspection copy and changes made directly there are overwritten by the next snapshot. The `mat_khau` column is deliberately omitted from the mirrored `nguoi_dung` table.

If synchronization stays disabled, check that Tomcat has all three variables. If the status table reports an error, check the JDBC URL, database credentials, network access, and permission to create tables in schema `public`.
