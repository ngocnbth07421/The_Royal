package util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import repository.DatPhongRepository;
import repository.HangThanhVienRepository;
import repository.KhachHangRepository;
import repository.QuanLyTaiChinhRepository;

/** Closes application-owned Hibernate resources when Tomcat stops or redeploys the webapp. */
@WebListener
public class HibernateLifecycleListener implements ServletContextListener {
    private static final ZoneId HOTEL_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static volatile boolean hibernateInitialized;
    private ScheduledExecutorService bookingLifecycle;
    private volatile LocalDate lastRevenueSummaryCheck;
    private volatile Integer lastMembershipTierReviewYear;

    public static void markHibernateInitialized() {
        hibernateInitialized = true;
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            int removedPayrollSamples = new QuanLyTaiChinhRepository().xoaLuongMauCu();
            if (removedPayrollSamples > 0)
                event.getServletContext().log("Removed " + removedPayrollSamples + " legacy demo payroll records.");
        } catch (RuntimeException e) {
            event.getServletContext().log("Could not remove legacy demo payroll records", e);
        }
        bookingLifecycle = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "the-royal-booking-lifecycle");
            thread.setDaemon(true);
            return thread;
        });
        bookingLifecycle.scheduleWithFixedDelay(() -> {
            DatPhongRepository repository = new DatPhongRepository();
            runLifecycleStep(event, "Could not release expired booking holds", repository::giaiPhongDatChoHetHan);
            runLifecycleStep(event, "Could not mark overdue bookings as no-show", repository::capNhatDonKhongDen);
            runLifecycleStep(event, "Could not expire pending VNPay transactions",
                    () -> new repository.ThanhToanRepository().hetHanGiaoDichVnPay());
            LocalDate today = LocalDate.now(HOTEL_ZONE);
            int currentYear = today.getYear();
            if (lastMembershipTierReviewYear == null || lastMembershipTierReviewYear != currentYear) {
                try {
                    HangThanhVienRepository.capNhatTatCaHangTheoNam();
                    lastMembershipTierReviewYear = currentYear;
                } catch (RuntimeException e) {
                    event.getServletContext().log("Could not automatically review membership tiers", e);
                }
            }
            if (!today.equals(lastRevenueSummaryCheck)) {
                try {
                    new QuanLyTaiChinhRepository().tuDongTongKetDoanhThuThangDaDong();
                    lastRevenueSummaryCheck = today;
                } catch (RuntimeException e) {
                    event.getServletContext().log("Could not automatically summarize closed-month revenue", e);
                }
            }
        }, 15, 15, TimeUnit.SECONDS);
        try {
            int linked = new KhachHangRepository().boSungTaiKhoanKhachHangTheoEmail();
            event.getServletContext().log("Linked " + linked + " customer profiles to matching KHACH_HANG accounts.");
        } catch (RuntimeException e) {
            event.getServletContext().log("Could not backfill customer account links", e);
        }
        if (SupabaseDataSource.isConfigured()) {
            SupabaseSyncService.start();
            event.getServletContext().log("Supabase sync enabled; SQL Server remains the primary database.");
        } else {
            event.getServletContext().log("Supabase sync is disabled: configure SUPABASE_DB_URL, SUPABASE_DB_USER, and SUPABASE_DB_PASSWORD.");
        }
    }

    private void runLifecycleStep(ServletContextEvent event, String message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            event.getServletContext().log(message, e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        try {
            if (bookingLifecycle != null) bookingLifecycle.shutdownNow();
            SupabaseSyncService.shutdown();
            if (hibernateInitialized) {
                HibernateConfig.shutdown();
            }
        } finally {
            SupabaseDataSource.shutdown();
            deregisterApplicationDrivers(event);
        }
    }

    private void deregisterApplicationDrivers(ServletContextEvent event) {
        ClassLoader applicationClassLoader = getClass().getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() != applicationClassLoader) {
                continue;
            }

            try {
                DriverManager.deregisterDriver(driver);
            } catch (SQLException e) {
                event.getServletContext().log("Could not deregister an application JDBC driver", e);
            }
        }
    }
}
