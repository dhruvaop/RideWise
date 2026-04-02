package com.airtribe.ridewise.model;

/**
 * Represents a registered rider in the system.
 * <p>
 * Association (not composition) with Ride — a Rider exists independently of any Ride.
 * SRP: holds only rider identity + location. No ride-booking logic here.
 */
public class Rider {

    private final String id;
    private final String name;
    private Location location;

    public Rider(String id, String name, Location location) {
        this.id       = id;
        this.name     = name;
        this.location = location;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String   getId()       { return id; }
    public String   getName()     { return name; }
    public Location getLocation() { return location; }

    // ── Mutators ─────────────────────────────────────────────────────────────

    public void setLocation(Location location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return String.format("Rider[id=%s, name=%s, location=%s]", id, name, location);
    }
}
