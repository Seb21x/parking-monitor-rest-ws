package aar.parking.rest.service;

import aar.parking.rest.config.AppConfig;
import aar.parking.rest.domain.Parking;
import aar.parking.rest.repository.ParkingRepository;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class AvailabilitySimulator {
    private static final AvailabilitySimulator INSTANCE = new AvailabilitySimulator();

    private final ParkingRepository repository = ParkingRepository.getInstance();
    private ScheduledExecutorService scheduler;

    private AvailabilitySimulator() {
    }

    public static AvailabilitySimulator getInstance() {
        return INSTANCE;
    }

    public synchronized void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        int interval = AppConfig.getSimulationIntervalSeconds();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ParkingAvailabilitySimulator");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(this::simulateCycle, interval, interval, TimeUnit.SECONDS);
        System.out.println("AvailabilitySimulator started with interval: " + interval + "s");
    }

    public synchronized void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
            System.out.println("AvailabilitySimulator stopped.");
        }
    }

    /**
     * Requirement 2:
     * "Cada cinco segundos se actualizará la disponibilidad de cada aparcamiento mediante una
     * variación aleatoria entera entre -5 y +5 plazas, limitando el resultado al intervalo
     * entre cero y su capacidad total. En cada ciclo se registrará la fecha y hora de la
     * actualización, aunque el número de plazas no cambie."
     */
    private void simulateCycle() {
        try {
            List<Parking> parkings = repository.findAll();
            for (Parking parking : parkings) {
                // Random variation between -5 and +5
                int delta = ThreadLocalRandom.current().nextInt(-5, 6);
                parking.updateAvailability(delta);
            }
        } catch (Exception e) {
            System.err.println("Error during availability simulation cycle: " + e.getMessage());
        }
    }
}
