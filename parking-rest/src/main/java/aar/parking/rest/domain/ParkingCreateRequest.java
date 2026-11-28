package aar.parking.rest.domain;

public class ParkingCreateRequest {
    private String name;
    private String zone;
    private Integer totalCapacity;

    public ParkingCreateRequest() {
    }

    public ParkingCreateRequest(String name, String zone, Integer totalCapacity) {
        this.name = name;
        this.zone = zone;
        this.totalCapacity = totalCapacity;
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

    public Integer getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(Integer totalCapacity) {
        this.totalCapacity = totalCapacity;
    }
}
