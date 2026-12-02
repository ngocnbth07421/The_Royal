package util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import repository.DatPhongRepository;

/** Closes application-owned Hibernate resources when Tomcat stops or redeploys the webapp. */
@WebListener
public class HibernateLifecycleListener implements ServletContextListener {
    private static volatile boolean hibernateInitialized;
    private ScheduledExecutorService bookingLifecycle;

    public static void markHibernateInitialized() {
        hibernateInitialized = true;
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        bookingLifecycle = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "the-royal-booking-lifecycle");
            thread.setDaemon(true);
            return thread;
        });
        bookingLifecycle.scheduleWithFixedDelay(() -> {
            try {
                DatPhongRepository repository = new DatPhongRepository();
                repository.giaiPhongDatChoHetHan();
                repository.capNhatDonKhongDen();
                new repository.ThanhToanRepository().hetHanGiaoDichVnPay();
            } catch (RuntimeException e) {
                event.getServletContext().log("Could not advance booking hold/no-show statuses", e);
            }
        }, 15, 15, TimeUnit.SECONDS);
        if (SupabaseDataSource.isConfigured()) {
            SupabaseSyncService.start();
            event.getServletContext().log("Supabase sync enabled; SQL Server remains the primary database.");
        } else {
            event.getServletContext().log("Supabase sync is disabled: configure SUPABASE_DB_URL, SUPABASE_DB_USER, and SUPABASE_DB_PASSWORD.");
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
