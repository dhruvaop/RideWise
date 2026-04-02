package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

import java.time.LocalTime;

/**
 * Surge-pricing strategy applied during peak hours.
 * <p>
 * Peak hours: 08:00–10:00 and 17:00–20:00 (morning & evening rush).
 * Surge multiplier: 1.5× the default fare.
 * <p>
 * Delegates base fare computation to {@link DefaultFareStrategy} (composition, not inheritance)
 * to honour DRY — avoids duplicating rate tables.
 */
public class PeakHourFareStrategy implements FareStrategy {

    private static final double SURGE_MULTIPLIER = 1.5;

    private static final LocalTime MORNING_START = LocalTime.of(8,  0);
    private static final LocalTime MORNING_END   = LocalTime.of(10, 0);
    private static final LocalTime EVENING_START = LocalTime.of(17, 0);
    private static final LocalTime EVENING_END   = LocalTime.of(20, 0);

    /** Delegated base calculator — composition over inheritance. */
    private final FareStrategy base = new DefaultFareStrategy();

    @Override
    public double calculateFare(Ride ride) {
        double baseFare = base.calculateFare(ride);
        return isPeakHour() ? baseFare * SURGE_MULTIPLIER : baseFare;
    }

    @Override
    public String strategyName() {
        return isPeakHour() ? "PeakHour(Surge×1.5)" : "PeakHour(Off-peak)";
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return isBetween(now, MORNING_START, MORNING_END)
            || isBetween(now, EVENING_START, EVENING_END);
    }

    private boolean isBetween(LocalTime time, LocalTime start, LocalTime end) {
        return !time.isBefore(start) && time.isBefore(end);
    }
}
