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
        // Predefined test zones: minimum 2 zones with 3 parking lots each
        // Zone: ZONE_CENTER
        save(new Parking("p-1", "Plaza Mayor Parking", "ZONE_CENTER", 120));
        save(new Parking("p-2", "Gran Via Parking", "ZONE_CENTER", 80));
        save(new Parking("p-3", "Puerta del Sol Parking", "ZONE_CENTER", 100));

        // Zone: ZONE_NORTH
        save(new Parking("p-4", "Chamartin Station Parking", "ZONE_NORTH", 150));
        save(new Parking("p-5", "La Paz Hospital Parking", "ZONE_NORTH", 90));
        save(new Parking("p-6", "Plaza Castilla Parking", "ZONE_NORTH", 110));
    }

    public List<Parking> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Parking> findById(String id) {
        if (id == null)
            return Optional.empty();
        return Optional.ofNullable(storage.get(id));
    }

    public List<Parking> findByZone(String zone) {
        if (zone == null)
            return new ArrayList<>();
        String normalized = normalizeZone(zone);
        return storage.values().stream()
                .filter(p -> normalized.equalsIgnoreCase(normalizeZone(p.getZone())))
                .collect(Collectors.toList());
    }

    public Parking save(Parking parking) {
        if (parking.getId() == null || parking.getId().trim().isEmpty()) {
            parking.setId("p-" + idCounter.incrementAndGet());
        }
        if (parking.getZone() != null) {
            parking.setZone(normalizeZone(parking.getZone()));
        }
        storage.put(parking.getId(), parking);
        return parking;
    }

    public boolean deleteById(String id) {
        if (id == null)
            return false;
        return storage.remove(id) != null;
    }

    private String normalizeZone(String zone) {
        if (zone == null) return "";
        String upper = zone.trim().toUpperCase();
        if ("ZONA_CENTRO".equals(upper)) return "ZONE_CENTER";
        if ("ZONA_NORTE".equals(upper)) return "ZONE_NORTH";
        return upper;
    }
}
