package aar.parking.ws.service;

import aar.parking.ws.domain.ParkingDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ParkingStateManager {
    private static final ParkingStateManager INSTANCE = new ParkingStateManager();

    // Map: parkingId -> ParkingDTO (latest data from REST API)
    private final ConcurrentHashMap<String, ParkingDTO> parkingsById = new ConcurrentHashMap<>();

    // Map: zone -> Set of tracked parkingIds
    private final ConcurrentHashMap<String, Set<String>> trackedByZone = new ConcurrentHashMap<>();

    private ParkingStateManager() {
    }

    public static ParkingStateManager getInstance() {
        return INSTANCE;
    }

    /**
     * Requirement 3.3: Updates internal catalog from REST API response.
     * If a parking is removed from REST, it automatically disappears from catalog and tracked panel.
     */
    public synchronized void updateCatalog(List<ParkingDTO> latestParkings) {
        if (latestParkings == null) return;

        Set<String> latestIds = new HashSet<>();
        for (ParkingDTO p : latestParkings) {
            parkingsById.put(p.getId(), p);
            latestIds.add(p.getId());
        }

        // Remove any parkings from local cache that no longer exist in REST
        parkingsById.keySet().removeIf(id -> !latestIds.contains(id));

        // Also clean up any tracked parkings in any zone that were deleted from REST
        for (Set<String> trackedSet : trackedByZone.values()) {
            trackedSet.removeIf(id -> !latestIds.contains(id));
        }
    }

    /**
     * Requirement 3.1 & 3.2: Add parking to zone's tracking panel.
     * Server-side validation: must belong to the user's selected zone.
     */
    public boolean trackParking(String zone, String parkingId) {
        if (zone == null || parkingId == null) return false;

        ParkingDTO parking = parkingsById.get(parkingId);
        if (parking == null) {
            throw new IllegalArgumentException("Parking does not exist");
        }
        if (!zone.equalsIgnoreCase(parking.getZone())) {
            throw new IllegalArgumentException("Parking belongs to zone '" + parking.getZone() + "', not '" + zone + "'");
        }

        Set<String> tracked = trackedByZone.computeIfAbsent(zone.toUpperCase(), k -> ConcurrentHashMap.newKeySet());
        return tracked.add(parkingId);
    }

    /**
     * Requirement 3.2: Remove parking from zone's tracking panel.
     */
    public boolean untrackParking(String zone, String parkingId) {
        if (zone == null || parkingId == null) return false;

        Set<String> tracked = trackedByZone.get(zone.toUpperCase());
        if (tracked != null) {
            return tracked.remove(parkingId);
        }
        return false;
    }

    /**
     * Builds state payload for clients in a specific zone.
     */
    public Map<String, Object> getZoneUpdatePayload(String zone) {
        String normalizedZone = zone.toUpperCase();
        Set<String> trackedIds = trackedByZone.getOrDefault(normalizedZone, Collections.emptySet());

        List<ParkingDTO> catalog = parkingsById.values().stream()
                .filter(p -> normalizedZone.equalsIgnoreCase(p.getZone()))
                .sorted(Comparator.comparing(ParkingDTO::getName))
                .map(p -> {
                    // Create copy with tracked flag
                    ParkingDTO copy = new ParkingDTO(p.getId(), p.getName(), p.getZone(), p.getTotalCapacity(), p.getAvailableSpaces(), p.getLastUpdated());
                    copy.setTracked(trackedIds.contains(p.getId()));
                    return copy;
                })
                .collect(Collectors.toList());

        List<ParkingDTO> trackedParkings = catalog.stream()
                .filter(ParkingDTO::isTracked)
                .collect(Collectors.toList());

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "ZONE_UPDATE");
        payload.put("zone", normalizedZone);
        payload.put("catalog", catalog);
        payload.put("trackedParkings", trackedParkings);
        return payload;
    }

    public Set<String> getActiveZones() {
        return parkingsById.values().stream()
                .map(ParkingDTO::getZone)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
    }
}
