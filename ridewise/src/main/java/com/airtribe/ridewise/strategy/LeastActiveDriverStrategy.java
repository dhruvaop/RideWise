package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.Comparator;
import java.util.List;

/**
 * Picks the driver who has completed the fewest total rides,
 * ensuring fair work distribution across the fleet.
 * <p>
 * Ties are broken by insertion order (stream stable sort).
 * LSP: fully interchangeable with any other {@link RideMatchingStrategy}.
 */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> availableDrivers) {
        if (availableDrivers.isEmpty()) {
            throw new NoDriverAvailableException(
                "No drivers available for rider: " + rider.getName()
            );
        }

        return availableDrivers.stream()
            .min(Comparator.comparingInt(Driver::getCompletedRides))
            .orElseThrow(() -> new NoDriverAvailableException("No drivers available."));
    }

    @Override
    public String toString() { return "LeastActive"; }
}
