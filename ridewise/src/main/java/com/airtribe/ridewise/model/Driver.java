package com.airtribe.ridewise.model;

/**
 * Represents a registered driver in the system.
 * <p>
 * Tracks availability and the number of completed rides (used by LeastActiveDriverStrategy).
 * SRP: pure data holder — no matching or fare logic.
 */
public class Driver {

    private final String id;
    private final String name;
    private final VehicleType vehicleType;
    private Location currentLocation;
    private boolean  available;
    private int      completedRides;   // used by LeastActiveDriverStrategy

    public Driver(String id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id              = id;
        this.name            = name;
        this.currentLocation = currentLocation;
        this.vehicleType     = vehicleType;
        this.available       = true;
        this.completedRides  = 0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String      getId()              { return id; }
    public String      getName()            { return name; }
    public VehicleType getVehicleType()     { return vehicleType; }
    public Location    getCurrentLocation() { return currentLocation; }
    public boolean     isAvailable()        { return available; }
    public int         getCompletedRides()  { return completedRides; }

    // ── Mutators ─────────────────────────────────────────────────────────────

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void incrementCompletedRides() {
        this.completedRides++;
    }

    @Override
    public String toString() {
        return String.format(
            "Driver[id=%s, name=%s, vehicle=%s, location=%s, available=%s, trips=%d]",
            id, name, vehicleType, currentLocation, available, completedRides
        );
    }
}
