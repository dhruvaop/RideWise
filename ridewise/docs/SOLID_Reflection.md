# SOLID Principles — Reflection

This document maps each SOLID principle to specific design decisions in RideWise.

---

## S — Single Responsibility Principle

> *A class should have only one reason to change.*

| Class | Single Responsibility |
|---|---|
| `Rider` | Holds rider identity and location only |
| `Driver` | Holds driver identity, location, availability, vehicle type |
| `Ride` | Represents a trip's data and state transitions |
| `FareReceipt` | Immutable receipt value object — created once, never mutated |
| `RiderService` | Registration and retrieval of riders only |
| `DriverService` | Registration, availability tracking, and listing of drivers |
| `RideService` | Orchestrates the ride lifecycle — delegates entity management |
| `IdGenerator` | One concern: generates unique prefixed IDs |
| `Location` | Encapsulates a 2D coordinate and distance calculation |

**What SRP prevented:** An anti-pattern would be putting fare calculation inside `Ride`,
or embedding driver matching inside `RideService` as a hardcoded algorithm.
Both would give those classes multiple reasons to change.

---

## O — Open/Closed Principle

> *Software entities should be open for extension, but closed for modification.*

RideWise achieves this via two strategy interfaces:

### Adding a new matching algorithm
```java
// Step 1: Implement the interface — that's it
public class PriorityDriverStrategy implements RideMatchingStrategy {
    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) { ... }
}

// Step 2: Inject it — zero changes to RideService
rideService.setMatchingStrategy(new PriorityDriverStrategy());
```

### Adding a new pricing model
```java
public class SubscriptionFareStrategy implements FareStrategy {
    @Override
    public double calculateFare(Ride ride) { ... }

    @Override
    public String strategyName() { return "Subscription"; }
}
```

`RideService`, `Ride`, and all existing strategies remain **unchanged**.

---

## L — Liskov Substitution Principle

> *Subtypes must be substitutable for their base types without altering program correctness.*

Both strategy hierarchies honour LSP:

- `NearestDriverStrategy` and `LeastActiveDriverStrategy` are fully interchangeable
  wherever `RideMatchingStrategy` is expected — same contract, same exceptions.
- `DefaultFareStrategy` and `PeakHourFareStrategy` are interchangeable wherever
  `FareStrategy` is expected — same return type, no hidden preconditions.

LSP would be **violated** if, say, `LeastActiveDriverStrategy` threw a different
unchecked exception or returned `null` instead of a `Driver` — callers that rely
on `NearestDriverStrategy`'s behaviour would break.

---

## I — Interface Segregation Principle

> *Clients should not be forced to depend on interfaces they do not use.*

Both strategy interfaces are intentionally narrow:

```java
// One method — one concern
public interface RideMatchingStrategy {
    Driver findDriver(Rider rider, List<Driver> drivers);
}

public interface FareStrategy {
    double calculateFare(Ride ride);
    String strategyName();   // lightweight — directly used in FareReceipt
}
```

A fat interface like `RideStrategy { findDriver(...); calculateFare(...); }` would
force every implementation to implement both concerns — an ISP violation.

---

## D — Dependency Inversion Principle

> *High-level modules should not depend on low-level modules. Both should depend on abstractions.*

`RideService` is the high-level orchestrator. It depends exclusively on:

```java
private RideMatchingStrategy matchingStrategy;  // abstraction
private FareStrategy         fareStrategy;      // abstraction
```

Concrete classes (`NearestDriverStrategy`, `DefaultFareStrategy`) are injected from
`Main.java`, the composition root. `RideService` never imports a concrete strategy.

```
Main (composition root)
  └─ injects ──→ RideService
                   depends on ──→ RideMatchingStrategy  ←── NearestDriverStrategy
                                  FareStrategy           ←── DefaultFareStrategy
```

This means the entire pricing or matching subsystem can be replaced without
touching `RideService` at all.
