package com.airtribe.ridewise.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable receipt generated when a ride completes.
 * <p>
 * Composed inside {@link Ride} — it holds no identity outside a completed trip.
 */
public class FareReceipt {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private final String        rideId;
    private final double        amount;
    private final String        pricingStrategy;
    private final LocalDateTime generatedAt;

    public FareReceipt(String rideId, double amount, String pricingStrategy) {
        this.rideId          = rideId;
        this.amount          = amount;
        this.pricingStrategy = pricingStrategy;
        this.generatedAt     = LocalDateTime.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String        getRideId()          { return rideId; }
    public double        getAmount()          { return amount; }
    public String        getPricingStrategy() { return pricingStrategy; }
    public LocalDateTime getGeneratedAt()     { return generatedAt; }

    @Override
    public String toString() {
        return String.format(
            "FareReceipt[rideId=%s, amount=₹%.2f, strategy=%s, at=%s]",
            rideId, amount, pricingStrategy, generatedAt.format(FMT)
        );
    }
}
