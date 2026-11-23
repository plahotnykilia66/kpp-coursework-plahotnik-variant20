package ua.edu.nupp.kpp.server;

public class Route {
    private Long id;
    private String routeNumber;
    private String startPoint;
    private String endpoint;
    private double importanceFactor;

    public Route() {
    }

    public Route(Long id, String routeNumber, String startPoint, String endpoint, double importanceFactor) {
        this.id = id;
        this.routeNumber = routeNumber;
        this.startPoint = startPoint;
        this.endpoint = endpoint;
        this.importanceFactor = importanceFactor;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRouteNumber() {
        return routeNumber;
    }

    public void setRouteNumber(String routeNumber) {
        this.routeNumber = routeNumber;
    }

    public String getStartPoint() {
        return startPoint;
    }

    public void setStartPoint(String startPoint) {
        this.startPoint = startPoint;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public double getImportanceFactor() {
        return importanceFactor;
    }

    public void setImportanceFactor(double importanceFactor) {
        this.importanceFactor = importanceFactor;
    }
}
