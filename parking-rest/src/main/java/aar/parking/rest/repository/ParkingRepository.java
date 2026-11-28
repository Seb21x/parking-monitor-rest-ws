package aar.parking.rest.repository;

import aar.parking.rest.domain.Parking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ParkingRepository {
    private static final ParkingRepository INSTANCE = new ParkingRepository();

    private final ConcurrentHashMap<String, Parking> storage = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(100);

    private ParkingRepository() {
        seedInitialData();
    }

    public static ParkingRepository getInstance() {
        return INSTANCE;
    }

    private void seedInitialData() {
        // Predefined test zones: minimum 2 zones with 3 parkings each (as required by section 3.1)
        // Zone: ZONA_CENTRO
        save(new Parking("p-1", "Aparcamiento Plaza Mayor", "ZONA_CENTRO", 120));
        save(new Parking("p-2", "Aparcamiento Gran Vía", "ZONA_CENTRO", 80));
        save(new Parking("p-3", "Aparcamiento Puerta del Sol", "ZONA_CENTRO", 100));

        // Zone: ZONA_NORTE
        save(new Parking("p-4", "Aparcamiento Estación Chamartín", "ZONA_NORTE", 150));
        save(new Parking("p-5", "Aparcamiento Hospital La Paz", "ZONA_NORTE", 90));
        save(new Parking("p-6", "Aparcamiento Plaza Castilla", "ZONA_NORTE", 110));
    }

    public List<Parking> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Parking> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(storage.get(id));
    }

    public List<Parking> findByZone(String zone) {
        if (zone == null) return new ArrayList<>();
        return storage.values().stream()
                .filter(p -> zone.equalsIgnoreCase(p.getZone()))
                .collect(Collectors.toList());
    }

    public Parking save(Parking parking) {
        if (parking.getId() == null || parking.getId().trim().isEmpty()) {
            parking.setId("p-" + idCounter.incrementAndGet());
        }
        storage.put(parking.getId(), parking);
        return parking;
    }

    public boolean deleteById(String id) {
        if (id == null) return false;
        return storage.remove(id) != null;
    }
}
