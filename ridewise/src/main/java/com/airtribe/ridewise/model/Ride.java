package com.airtribe.ridewise.model;

/**
 * Central aggregate representing a single trip.
 * <p>
 * Composition with FareReceipt — a receipt is created as part of the ride's
 * lifecycle and has no meaning outside it.
 * Association with Rider and Driver — they exist independently.
 */
public class Ride {

    private final String     id;
    private final Rider      rider;
    private Driver           driver;          // set during ASSIGNED transition
    private final double     distance;
    private RideStatus       status;
    private FareReceipt      fareReceipt;     // composed in on COMPLETED

    public Ride(String id, Rider rider, double distance) {
        this.id       = id;
        this.rider    = rider;
        this.distance = distance;
        this.status   = RideStatus.REQUESTED;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String      getId()          { return id; }
    public Rider       getRider()       { return rider; }
    public Driver      getDriver()      { return driver; }
    public double      getDistance()    { return distance; }
    public RideStatus  getStatus()      { return status; }
    public FareReceipt getFareReceipt() { return fareReceipt; }

    // ── State transitions ────────────────────────────────────────────────────

    public void assignDriver(Driver driver) {
        this.driver = driver;
        this.status = RideStatus.ASSIGNED;
    }

    public void complete(FareReceipt receipt) {
        this.fareReceipt = receipt;
        this.status      = RideStatus.COMPLETED;
    }

    public void cancel() {
        this.status = RideStatus.CANCELLED;
    }

    @Override
    public String toString() {
        String driverInfo = driver != null ? driver.getName() : "unassigned";
        return String.format(
            "Ride[id=%s, rider=%s, driver=%s, distance=%.1f km, status=%s]",
            id, rider.getName(), driverInfo, distance, status
        );
    }
}
