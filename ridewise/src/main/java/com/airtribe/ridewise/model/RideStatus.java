package com.airtribe.ridewise.model;

/**
 * Lifecycle states of a Ride.
 * Transitions: REQUESTED → ASSIGNED → COMPLETED
 *                        ↘ CANCELLED
 */
public enum RideStatus {
    REQUESTED,
    ASSIGNED,
    COMPLETED,
    CANCELLED
}
