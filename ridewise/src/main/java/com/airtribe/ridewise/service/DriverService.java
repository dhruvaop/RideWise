package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages the lifecycle of {@link Driver} entities.
 * <p>
 * SRP: driver registration, availability toggling, and listing.
 * Law of Demeter: callers get drivers or lists — they never navigate through
 * intermediate objects owned by this service.
 */
public class DriverService {

    private final Map<String, Driver> driverStore = new LinkedHashMap<>();

    /**
     * Register a new driver and return the created entity.
     */
    public Driver registerDriver(String name, double x, double y, VehicleType vehicleType) {
        String id     = IdGenerator.nextDriverId();
        Driver driver = new Driver(id, name, new Location(x, y), vehicleType);
        driverStore.put(id, driver);
        return driver;
    }

    /**
     * Retrieve a driver by ID.
     *
     * @throws IllegalArgumentException if the ID is not found
     */
    public Driver getDriverById(String id) {
        return Optional.ofNullable(driverStore.get(id))
            .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + id));
    }

    /** All currently available drivers (snapshot — safe to pass to strategies). */
    public List<Driver> getAvailableDrivers() {
        return driverStore.values().stream()
            .filter(Driver::isAvailable)
            .collect(Collectors.toList());
    }

    /** All registered drivers (read-only view). */
    public Collection<Driver> getAllDrivers() {
        return Collections.unmodifiableCollection(driverStore.values());
    }

    /**
     * Mark a driver as unavailable (called when a ride is assigned).
     */
    public void markUnavailable(Driver driver) {
        driver.setAvailable(false);
    }

    /**
     * Mark a driver as available again and increment their completed ride count
     * (called when a ride is completed).
     */
    public void markAvailableAfterRide(Driver driver) {
        driver.setAvailable(true);
        driver.incrementCompletedRides();
    }
}
