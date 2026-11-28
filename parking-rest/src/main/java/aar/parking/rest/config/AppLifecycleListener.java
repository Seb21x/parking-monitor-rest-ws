package aar.parking.rest.config;

import aar.parking.rest.service.AvailabilitySimulator;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppLifecycleListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("[AppLifecycleListener] Context initialized. Starting background availability simulator...");
        AvailabilitySimulator.getInstance().start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("[AppLifecycleListener] Context destroying. Stopping background availability simulator...");
        AvailabilitySimulator.getInstance().stop();
    }
}
