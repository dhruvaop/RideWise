package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Strategy interface for fare calculation.
 * <p>
 * OCP: new pricing models (surge, subscription, promo) are added by implementing this
 *      interface — no existing code is modified.
 * ISP: single-method interface with one clear concern.
 * DIP: RideService depends on this abstraction.
 */
public interface FareStrategy {

    /**
     * Compute the total fare for a completed ride.
     *
     * @param ride the ride to price (distance and vehicle type are used)
     * @return fare amount in ₹ (INR)
     */
    double calculateFare(Ride ride);

    /**
     * Human-readable name of the strategy — used in the FareReceipt.
     */
    String strategyName();
}
