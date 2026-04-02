package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.List;

/**
 * Strategy interface for driver matching.
 * <p>
 * OCP: new matching algorithms are added by implementing this interface —
 *      no existing code is modified.
 * ISP: kept deliberately narrow — only one responsibility.
 * DIP: RideService depends on this abstraction, never on concrete classes.
 */
public interface RideMatchingStrategy {

    /**
     * Select the best available driver for the requesting rider.
     *
     * @param rider           the rider requesting a ride
     * @param availableDrivers list of currently available drivers (never null)
     * @return the chosen driver (never null — throw {@link com.airtribe.ridewise.exception.NoDriverAvailableException} if none found)
     */
    Driver findDriver(Rider rider, List<Driver> availableDrivers);
}
