package aar.parking.ws.config;

import aar.parking.ws.service.RestSyncScheduler;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppLifecycleListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("[AppLifecycleListener - WS] Starting periodic REST synchronization scheduler...");
        RestSyncScheduler.getInstance().start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("[AppLifecycleListener - WS] Stopping REST synchronization scheduler...");
        RestSyncScheduler.getInstance().stop();
    }
}
