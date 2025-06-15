package at.ac.tuwien.sepr.groupphase.backend.entity;

public enum TransportationMode {
    DRIVE(true),
    TRANSIT(true),
    WALK(true),
    BICYCLE(true),
    FLIGHT(false);

    private final boolean supportsGoogleRoutes;

    TransportationMode(boolean supportsGoogleRoutes) {
        this.supportsGoogleRoutes = supportsGoogleRoutes;
    }

    public boolean supportsGoogleRoutes() {
        return supportsGoogleRoutes;
    }
}