package com.airtribe.ridewise.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Central ID generator — produces predictable, human-readable IDs for the console demo.
 * Using short prefixed integers instead of UUIDs to keep console output readable.
 * <p>
 * SRP: purely responsible for ID generation — nothing else.
 */
public final class IdGenerator {

    private static final AtomicInteger riderCounter  = new AtomicInteger(1);
    private static final AtomicInteger driverCounter = new AtomicInteger(1);
    private static final AtomicInteger rideCounter   = new AtomicInteger(1);

    private IdGenerator() { /* utility class — no instantiation */ }

    public static String nextRiderId()  { return "R" + riderCounter.getAndIncrement(); }
    public static String nextDriverId() { return "D" + driverCounter.getAndIncrement(); }
    public static String nextRideId()   { return "RIDE" + rideCounter.getAndIncrement(); }
}
