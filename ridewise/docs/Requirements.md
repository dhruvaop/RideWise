# Requirements

## A. Functional Requirements

| # | Requirement | Status | Implemented In |
|---|---|---|---|
| FR1 | Register Riders | ✅ | `RiderService.registerRider()` |
| FR2 | Register Drivers | ✅ | `DriverService.registerDriver()` |
| FR3 | Show available drivers | ✅ | `DriverService.getAvailableDrivers()` |
| FR4 | Request a ride | ✅ | `RideService.requestRide()` |
| FR5 | Match ride to driver using a strategy | ✅ | `RideMatchingStrategy` implementations |
| FR6 | Calculate fare using a pricing strategy | ✅ | `FareStrategy` implementations |
| FR7 | Track ride status (REQUESTED → ASSIGNED → COMPLETED / CANCELLED) | ✅ | `RideStatus` enum + `Ride` state methods |

---

## B. Non-Functional Requirements

| # | Requirement | How It's Met |
|---|---|---|
| NFR1 | Easily extendable pricing algorithm | Implement `FareStrategy` — zero existing code changes |
| NFR2 | Easily change driver matching logic | Implement `RideMatchingStrategy` — inject into `RideService` |
| NFR3 | Low coupling between services | Services communicate through interfaces; `RideService` only knows about `DriverService`, not `RiderService` |
| NFR4 | Maintainable and readable code | One class = one responsibility; JavaDoc on every public API; no deep call chains |

---

## C. Strategy Extensions (OCP Demo)

Future strategies that can be added **without modifying existing code**:

### Matching Strategies
- `HighestRatedDriverStrategy` — prefer drivers with best ratings
- `VehicleTypeFilterStrategy` — only match drivers with a requested vehicle type
- `ZoneBasedStrategy` — match within geographic zones

### Fare Strategies
- `SubscriptionFareStrategy` — flat monthly fee, free per-ride below threshold
- `PromoCodeFareStrategy` — decorator that applies a discount on top of any base strategy
- `NightSurgeFareStrategy` — multiplier between 22:00 and 05:00

---

## D. Out of Scope (YAGNI)

The following were deliberately excluded to keep focus on LLD quality:

- Persistent storage (database / file system)
- Authentication or user sessions
- Real-time GPS or map integration
- Payment processing
- Driver ratings or reviews
- REST API layer
- Unit test suite (noted as a natural next step)
