package util;

import entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;

import java.util.Properties;

/** Central Hibernate configuration. Credentials are supplied through environment variables. */
public final class HibernateConfig {
    private static final SessionFactory FACTORY;

    static {
        String url = env("DB_URL",
                "jdbc:sqlserver://localhost:1433;databaseName=THE_ROYAL;encrypt=true;trustServerCertificate=true;");
        String user = requiredEnv("sa");
        String password = requiredEnv("123456");

        Configuration conf = new Configuration();
        Properties properties = new Properties();
        properties.put(Environment.DIALECT, "org.hibernate.dialect.SQLServer2016Dialect");
        properties.put(Environment.DRIVER, "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        properties.put(Environment.URL, url);
        properties.put(Environment.USER, user);
        properties.put(Environment.PASS, password);
        properties.put(Environment.SHOW_SQL, env("HIBERNATE_SHOW_SQL", "false"));
        properties.put(Environment.FORMAT_SQL, "true");

        conf.addAnnotatedClass(TienNghi.class);
        conf.addAnnotatedClass(DatPhong.class);
        conf.addAnnotatedClass(DatPhongChiTiet.class);
        conf.addAnnotatedClass(KhachHang.class);
        conf.addAnnotatedClass(LichSuDatPhong.class);
        conf.addAnnotatedClass(Phong.class);
        conf.addAnnotatedClass(LoaiPhong.class);
        conf.addAnnotatedClass(HangPhong.class);
        conf.addAnnotatedClass(LoaiGiuong.class);

        conf.setProperties(properties);
        ServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(conf.getProperties()).build();
        try {
            FACTORY = conf.buildSessionFactory(registry);
        } catch (Throwable e) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw new ExceptionInInitializerError(e);
        }
    }

    private HibernateConfig() { }

    public static SessionFactory getFACTORY() { return FACTORY; }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu biến môi trường " + key
                    + ". Hãy cấu hình thông tin kết nối SQL Server trước khi chạy ứng dụng.");
        }
        return value.trim();
    }
}
