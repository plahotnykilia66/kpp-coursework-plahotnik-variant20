package ua.edu.nupp.kpp.server;

public class Vehicle {
    private Long id;
    private long routeId;
    private String boardNumber;
    private String licenseNumber;

    public Vehicle() {
    }

    public Vehicle(Long id, long routeId, String boardNumber, String licenseNumber) {
        this.id = id;
        this.routeId = routeId;
        this.boardNumber = boardNumber;
        this.licenseNumber = licenseNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getRouteId() {
        return routeId;
    }

    public void setRouteId(long routeId) {
        this.routeId = routeId;
    }

    public String getBoardNumber() {
        return boardNumber;
    }

    public void setBoardNumber(String boardNumber) {
        this.boardNumber = boardNumber;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }
}
