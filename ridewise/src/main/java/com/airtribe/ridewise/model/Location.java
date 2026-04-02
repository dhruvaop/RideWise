package com.airtribe.ridewise.model;

/**
 * Value object representing a 2D geographic coordinate.
 * Kept intentionally simple (KISS) — no dependency on external mapping libs.
 */
public class Location {

    private final double x;
    private final double y;

    public Location(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public double getY() { return y; }

    /**
     * Euclidean distance to another location (acts as a proxy for km in demo).
     */
    public double distanceTo(Location other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return String.format("(%.1f, %.1f)", x, y);
    }
}
