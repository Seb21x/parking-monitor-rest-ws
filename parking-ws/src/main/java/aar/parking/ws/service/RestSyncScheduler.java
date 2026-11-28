package aar.parking.ws.service;

import aar.parking.ws.config.AppConfig;
import aar.parking.ws.domain.ParkingDTO;
import aar.parking.ws.websocket.ParkingWebSocketEndpoint;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RestSyncScheduler {
    private static final RestSyncScheduler INSTANCE = new RestSyncScheduler();

    private final RestClientService restClient = RestClientService.getInstance();
    private final ParkingStateManager stateManager = ParkingStateManager.getInstance();
    private ScheduledExecutorService scheduler;

    private RestSyncScheduler() {
    }

    public static RestSyncScheduler getInstance() {
        return INSTANCE;
    }

    public synchronized void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        // Perform initial fetch immediately
        pollRestService();

        int interval = AppConfig.getPollIntervalSeconds();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RestSyncScheduler");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(this::pollRestService, interval, interval, TimeUnit.SECONDS);
        System.out.println("[RestSyncScheduler] Started polling REST API every " + interval + "s");
    }

    public synchronized void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
            System.out.println("[RestSyncScheduler] Stopped.");
        }
    }

    /**
     * Requirement 3.3:
     * "La información de los aparcamientos se obtendrá mediante consultas periódicas al servicio REST...
     * El número de consultas periódicas realizadas al servicio REST no deberá aumentar por el mero
     * hecho de que se conecten más usuarios a un mismo panel de seguimiento."
     */
    private void pollRestService() {
        try {
            List<ParkingDTO> latestParkings = restClient.fetchAllParkings();
            if (!latestParkings.isEmpty()) {
                stateManager.updateCatalog(latestParkings);
                // Broadcast updated availability to all active WebSocket sessions in their respective zones
                ParkingWebSocketEndpoint.broadcastPeriodicUpdates();
            }
        } catch (Exception e) {
            System.err.println("[RestSyncScheduler] Error during REST sync cycle: " + e.getMessage());
        }
    }
}
