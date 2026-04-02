package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Orchestrates the ride lifecycle: request → assign → complete / cancel.
 * <p>
 * DIP: depends on {@link RideMatchingStrategy} and {@link FareStrategy} interfaces —
 *      not on concrete classes.  Strategies are injected via constructor.
 * OCP: adding a new matching or pricing algorithm requires zero changes here.
 * SRP: coordinates ride flow only — entity management lives in Rider/DriverService.
 * Law of Demeter: only calls methods on objects it directly owns or receives as params.
 */
public class RideService {

    private final DriverService        driverService;
    private       RideMatchingStrategy matchingStrategy;
    private       FareStrategy         fareStrategy;

    private final Map<String, Ride> rideStore = new LinkedHashMap<>();

    public RideService(DriverService driverService,
                       RideMatchingStrategy matchingStrategy,
                       FareStrategy fareStrategy) {
        this.driverService    = driverService;
        this.matchingStrategy = matchingStrategy;
        this.fareStrategy     = fareStrategy;
    }

    // ── Strategy hot-swap (OCP demo) ─────────────────────────────────────────

    public void setMatchingStrategy(RideMatchingStrategy matchingStrategy) {
        this.matchingStrategy = matchingStrategy;
    }

    public void setFareStrategy(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    public RideMatchingStrategy getMatchingStrategy() { return matchingStrategy; }
    public FareStrategy         getFareStrategy()     { return fareStrategy; }

    // ── Core operations ──────────────────────────────────────────────────────

    /**
     * Create a new ride request and immediately match it to a driver.
     *
     * @param rider    the requesting rider
     * @param distance estimated distance in km
     * @return the newly created and ASSIGNED {@link Ride}
     * @throws NoDriverAvailableException if no drivers are available
     */
    public Ride requestRide(Rider rider, double distance) {
        List<Driver> available = driverService.getAvailableDrivers();
        Driver       driver    = matchingStrategy.findDriver(rider, available);

        String rideId = IdGenerator.nextRideId();
        Ride   ride   = new Ride(rideId, rider, distance);
        ride.assignDriver(driver);

        driverService.markUnavailable(driver);
        rideStore.put(rideId, ride);

        return ride;
    }

    /**
     * Complete an ASSIGNED ride: calculates fare, creates receipt, frees driver.
     *
     * @param rideId ID of the ride to complete
     * @return the generated {@link FareReceipt}
     * @throws IllegalStateException    if the ride is not in ASSIGNED state
     * @throws IllegalArgumentException if the ride ID is not found
     */
    public FareReceipt completeRide(String rideId) {
        Ride ride = getRideById(rideId);

        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new IllegalStateException(
                "Ride " + rideId + " cannot be completed from state: " + ride.getStatus()
            );
        }

        double      amount  = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(rideId, amount, fareStrategy.strategyName());

        ride.complete(receipt);
        driverService.markAvailableAfterRide(ride.getDriver());

        return receipt;
    }

    /**
     * Cancel an ASSIGNED or REQUESTED ride and free the driver (if assigned).
     *
     * @throws IllegalStateException if the ride cannot be cancelled
     */
    public void cancelRide(String rideId) {
        Ride ride = getRideById(rideId);

        if (ride.getStatus() == RideStatus.COMPLETED || ride.getStatus() == RideStatus.CANCELLED) {
            throw new IllegalStateException(
                "Ride " + rideId + " cannot be cancelled from state: " + ride.getStatus()
            );
        }

        if (ride.getDriver() != null) {
            driverService.markAvailableAfterRide(ride.getDriver());
        }
        ride.cancel();
    }

    // ── Query helpers ────────────────────────────────────────────────────────

    public Ride getRideById(String rideId) {
        return Optional.ofNullable(rideStore.get(rideId))
            .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));
    }

    public Collection<Ride> getAllRides() {
        return Collections.unmodifiableCollection(rideStore.values());
    }

    public List<Ride> getRidesByStatus(RideStatus status) {
        return rideStore.values().stream()
            .filter(r -> r.getStatus() == status)
            .collect(Collectors.toList());
    }
}
