package util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

/** Closes application-owned Hibernate resources when Tomcat stops or redeploys the webapp. */
@WebListener
public class HibernateLifecycleListener implements ServletContextListener {
    private static volatile boolean hibernateInitialized;

    public static void markHibernateInitialized() {
        hibernateInitialized = true;
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        try {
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
