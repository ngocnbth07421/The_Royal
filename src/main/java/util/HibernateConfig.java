package util;

import entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;

import java.io.InputStream;
import java.util.Properties;

public class HibernateConfig {
    private static final SessionFactory FACTORY;

    static {
        try {
            // 1. Đọc thông số từ file db.properties giống DBConnect
            Properties dbProps = new Properties();
            try (InputStream is = HibernateConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (is == null) {
                    throw new RuntimeException("Không tìm thấy file db.properties!");
                }
                dbProps.load(is);
            }

            String hostname = dbProps.getProperty("db.hostname", "localhost").trim();
            String port = dbProps.getProperty("db.port", "1433").trim();
            String dbName = dbProps.getProperty("db.dbname", "THE_ROYAL").trim();
            String username = dbProps.getProperty("db.username", "sa").trim();
            String environmentPassword = System.getenv("DB_PASSWORD");
            String password = environmentPassword == null || environmentPassword.isBlank()
                    ? dbProps.getProperty("db.password", "")
                    : environmentPassword;
            password = password == null ? "" : password.trim();
            if (password.isEmpty()) {
                throw new IllegalStateException("Cần cấu hình db.password trong db.properties hoặc biến môi trường DB_PASSWORD.");
            }

            String connectionUrl = "jdbc:sqlserver://" + hostname + ":" + port + ";"
                    + "databaseName=" + dbName + ";encrypt=true;trustServerCertificate=true;";

            // 2. Cấu hình Hibernate
            Configuration conf = new Configuration();
            Properties properties = new Properties();

            properties.put(Environment.DIALECT, "org.hibernate.dialect.SQLServer2016Dialect");
            properties.put(Environment.DRIVER, "com.microsoft.sqlserver.jdbc.SQLServerDriver");
            properties.put(Environment.URL, connectionUrl);
            properties.put(Environment.USER, username);
            properties.put(Environment.PASS, password);
            properties.put(Environment.SHOW_SQL, "true");

            // 3. Tích hợp HikariCP Connection Pool cho Hibernate
            properties.put(Environment.CONNECTION_PROVIDER, "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");
            properties.put("hibernate.hikari.maximumPoolSize", "20");     // Tối đa 20 kết nối
            properties.put("hibernate.hikari.minimumIdle", "5");          // Duy trì sẵn 5 kết nối rảnh
            properties.put("hibernate.hikari.connectionTimeout", "15000"); // Chờ tối đa 15s
            properties.put("hibernate.hikari.idleTimeout", "300000");      // Đóng kết nối rảnh sau 5 phút
            properties.put("hibernate.hikari.maxLifetime", "1200000");     // Vòng đời tối đa 20 phút

            // Khai báo các Entity
            conf.addAnnotatedClass(TienNghi.class);
            conf.addAnnotatedClass(DatPhong.class);
            conf.addAnnotatedClass(DatPhongChiTiet.class);
            conf.addAnnotatedClass(KhachHang.class);
            conf.addAnnotatedClass(LichSuDatPhong.class);
            conf.addAnnotatedClass(Phong.class);
            conf.addAnnotatedClass(LoaiPhong.class);
            conf.addAnnotatedClass(HangPhong.class);
            conf.addAnnotatedClass(LoaiGiuong.class);
            conf.addAnnotatedClass(DanhGia.class);
            conf.addAnnotatedClass(DichVu.class);
            conf.addAnnotatedClass(SuDungDichVu.class);
            conf.addAnnotatedClass(MaGiamGia.class);
            conf.addAnnotatedClass(KhachHangMaGiamGia.class);
            conf.addAnnotatedClass(NguoiDung.class);
            conf.addAnnotatedClass(NhanVien.class);
            conf.addAnnotatedClass(NhiemVuDonPhong.class);
            conf.addAnnotatedClass(Tang.class);
            conf.addAnnotatedClass(ThanhToan.class);
            conf.addAnnotatedClass(TheThanhVien.class);
            conf.addAnnotatedClass(TienNghiPhong.class);
            conf.addAnnotatedClass(ToaNha.class);
            conf.addAnnotatedClass(VaiTro.class);
            conf.addAnnotatedClass(HangThanhVien.class);
            conf.addAnnotatedClass(KhachLuuTruChiTiet.class);
            conf.addAnnotatedClass(LichSuDoiPhong.class);
            conf.addAnnotatedClass(PhongYeuCau.class);
            conf.addAnnotatedClass(YeuCauDatPhong.class);
            conf.addAnnotatedClass(BangLuong.class);
            conf.addAnnotatedClass(DanhMucChi.class);
            conf.addAnnotatedClass(BangThuChi.class);

            conf.setProperties(properties);

            ServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .applySettings(conf.getProperties()).build();

            FACTORY = conf.buildSessionFactory(registry);
            HibernateLifecycleListener.markHibernateInitialized();
        } catch (Exception e) {
            e.printStackTrace();
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getFACTORY() {
        return FACTORY;
    }

    // Hàm đóng SessionFactory (và đóng luôn HikariCP Pool bên trong nó) khi tắt app
    public static void shutdown() {
        if (FACTORY != null && !FACTORY.isClosed()) {
            FACTORY.close();
            System.out.println("[Hibernate] Đã đóng SessionFactory và HikariCP Pool an toàn.");
        }
    }

    public static void main(String[] args) {
        // Test tốc độ mở Session
        long t1 = System.currentTimeMillis();
        try (var session1 = getFACTORY().openSession()) {
            System.out.println("Lần 1 (Khởi tạo Pool): " + (System.currentTimeMillis() - t1) + "ms");
        }

        long t2 = System.currentTimeMillis();
        try (var session2 = getFACTORY().openSession()) {
            System.out.println("Lần 2 (Lấy từ Pool): " + (System.currentTimeMillis() - t2) + "ms");
        }
    }
}
