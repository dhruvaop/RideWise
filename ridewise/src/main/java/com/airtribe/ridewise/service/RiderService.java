package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Manages the lifecycle of {@link Rider} entities.
 * <p>
 * SRP: only responsible for rider registration and retrieval.
 * No ride logic lives here — that belongs in RideService.
 */
public class RiderService {

    /** In-memory store — insertion order preserved for predictable console output. */
    private final Map<String, Rider> riderStore = new LinkedHashMap<>();

    /**
     * Register a new rider and return the created entity.
     */
    public Rider registerRider(String name, double x, double y) {
        String id    = IdGenerator.nextRiderId();
        Rider  rider = new Rider(id, name, new Location(x, y));
        riderStore.put(id, rider);
        return rider;
    }

    /**
     * Retrieve a rider by ID.
     *
     * @throws IllegalArgumentException if the ID is not found
     */
    public Rider getRiderById(String id) {
        return Optional.ofNullable(riderStore.get(id))
            .orElseThrow(() -> new IllegalArgumentException("Rider not found: " + id));
    }

    /** All registered riders (read-only view). */
    public Collection<Rider> getAllRiders() {
        return Collections.unmodifiableCollection(riderStore.values());
    }
}
