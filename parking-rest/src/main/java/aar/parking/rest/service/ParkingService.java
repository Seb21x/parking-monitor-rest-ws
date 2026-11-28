package aar.parking.rest.service;

import aar.parking.rest.domain.Parking;
import aar.parking.rest.domain.ParkingCreateRequest;
import aar.parking.rest.repository.ParkingRepository;

import java.util.List;
import java.util.Optional;

public class ParkingService {
    private static final ParkingService INSTANCE = new ParkingService();

    private final ParkingRepository repository = ParkingRepository.getInstance();

    private ParkingService() {
    }

    public static ParkingService getInstance() {
        return INSTANCE;
    }

    public List<Parking> getAllParkings() {
        return repository.findAll();
    }

    public Optional<Parking> getParkingById(String id) {
        return repository.findById(id);
    }

    public List<Parking> getParkingsByZone(String zone) {
        return repository.findByZone(zone);
    }

    public Parking registerParking(ParkingCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Parking data is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Parking name cannot be empty");
        }
        if (request.getZone() == null || request.getZone().trim().isEmpty()) {
            throw new IllegalArgumentException("Zone cannot be empty");
        }
        if (request.getTotalCapacity() == null || request.getTotalCapacity() <= 0) {
            throw new IllegalArgumentException("Total capacity must be a positive integer");
        }

        // Initially all spaces are available
        Parking parking = new Parking(null, request.getName().trim(), request.getZone().trim().toUpperCase(), request.getTotalCapacity());
        return repository.save(parking);
    }

    public boolean deleteParking(String id) {
        return repository.deleteById(id);
    }
}
