package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Base fare calculation: flat per-km rate based on vehicle type.
 * <pre>
 *   BIKE  → ₹8  / km
 *   AUTO  → ₹12 / km
 *   CAR   → ₹16 / km
 * </pre>
 * A minimum fare of ₹30 is applied regardless of distance.
 */
public class DefaultFareStrategy implements FareStrategy {

    private static final double BIKE_RATE = 8.0;
    private static final double AUTO_RATE = 12.0;
    private static final double CAR_RATE  = 16.0;
    private static final double MIN_FARE  = 30.0;

    @Override
    public double calculateFare(Ride ride) {
        double ratePerKm = switch (ride.getDriver().getVehicleType()) {
            case BIKE -> BIKE_RATE;
            case AUTO -> AUTO_RATE;
            case CAR  -> CAR_RATE;
        };
        double fare = ride.getDistance() * ratePerKm;
        return Math.max(fare, MIN_FARE);
    }

    @Override
    public String strategyName() { return "Default"; }
}
