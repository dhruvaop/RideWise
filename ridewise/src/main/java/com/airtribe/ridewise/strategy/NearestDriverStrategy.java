package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.Comparator;
import java.util.List;

/**
 * Picks the geographically nearest available driver.
 * <p>
 * Uses Euclidean distance between rider and driver coordinates.
 * LSP: can replace any other {@link RideMatchingStrategy} without breaking callers.
 */
public class NearestDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> availableDrivers) {
        if (availableDrivers.isEmpty()) {
            throw new NoDriverAvailableException(
                "No drivers available near " + rider.getLocation()
            );
        }

        return availableDrivers.stream()
            .min(Comparator.comparingDouble(
                driver -> driver.getCurrentLocation().distanceTo(rider.getLocation())
            ))
            .orElseThrow(() -> new NoDriverAvailableException("No drivers available."));
    }

    @Override
    public String toString() { return "NearestDriver"; }
}
