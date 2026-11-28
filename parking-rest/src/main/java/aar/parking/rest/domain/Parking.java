package aar.parking.rest.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Parking {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private String id;
    private String name;
    private String zone;
    private int totalCapacity;
    private int availableSpaces;
    private String lastUpdated;

    public Parking() {
    }

    public Parking(String id, String name, String zone, int totalCapacity) {
        this.id = id;
        this.name = name;
        this.zone = zone;
        this.totalCapacity = totalCapacity;
        this.availableSpaces = totalCapacity;
        this.lastUpdated = LocalDateTime.now().format(FORMATTER);
    }

    public Parking(String id, String name, String zone, int totalCapacity, int availableSpaces, String lastUpdated) {
        this.id = id;
        this.name = name;
        this.zone = zone;
        this.totalCapacity = totalCapacity;
        this.availableSpaces = availableSpaces;
        this.lastUpdated = lastUpdated;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public int getAvailableSpaces() {
        return availableSpaces;
    }

    public void setAvailableSpaces(int availableSpaces) {
        this.availableSpaces = availableSpaces;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public void updateAvailability(int delta) {
        int newAvailability = this.availableSpaces + delta;
        if (newAvailability < 0) {
            newAvailability = 0;
        } else if (newAvailability > this.totalCapacity) {
            newAvailability = this.totalCapacity;
        }
        this.availableSpaces = newAvailability;
        this.lastUpdated = LocalDateTime.now().format(FORMATTER);
    }
}
