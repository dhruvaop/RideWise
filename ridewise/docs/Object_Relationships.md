# Object Relationships

## Relationship Types Used

### Association
> Object A *uses* or *references* Object B, but does not own it.
> B's lifecycle is independent of A's.

### Composition
> Object A *owns* Object B. B cannot exist without A.
> When A is destroyed, B is destroyed with it.

---

## Mapping

| From | To | Type | Reason |
|---|---|---|---|
| `Rider` | `Ride` | **Association** | A Rider exists before any Ride and persists after it. `RiderService` stores riders; `Ride` only holds a reference. |
| `Driver` | `Ride` | **Association** | A Driver exists independently and is simply referenced by the Ride during its lifecycle. |
| `Ride` | `FareReceipt` | **Composition** | A FareReceipt is created *inside* `Ride.complete()`. It has no identity or meaning outside the Ride that generated it. |
| `RideService` | `RideMatchingStrategy` | **Association** (via DIP) | Strategy is injected and can be swapped — it exists independently of RideService. |
| `RideService` | `FareStrategy` | **Association** (via DIP) | Same reasoning as above. |
| `PeakHourFareStrategy` | `DefaultFareStrategy` | **Composition** | PeakHour owns and delegates to a Default instance; the composed object has no external lifecycle. |
| `RideService` | `DriverService` | **Association** | DriverService is injected into RideService. Both are managed by the composition root (`Main`). |

---

## Why these choices matter

### `Ride` ◆──── `FareReceipt` (Composition)
A receipt is meaningless without the ride that generated it. Modelling this as
composition prevents orphan receipts and makes it impossible to accidentally create
a receipt without a ride context. The `Ride.complete(FareReceipt)` method is the
only entry point — the receipt is set atomically with the status transition.

### `Rider` ──→ `Ride` (Association, not Composition)
If Riders owned Rides, deleting a Rider would cascade-delete all their trip history —
undesirable in any real system. Keeping this as association allows the ride history
to outlive individual riders (e.g., for billing or audit purposes).

### `RideService` ──→ `RideMatchingStrategy` (Interface Association)
Because RideService holds an *interface reference*, not a concrete type, the
dependency arrow points to the abstraction. This is the DIP in action — the
high-level module (`RideService`) and the low-level module (`NearestDriverStrategy`)
both depend on the abstraction, never on each other directly.

---

## Lifecycle Diagram

```
  Main (startup)
    │
    ├── creates ──→ RiderService  (stores Riders)
    ├── creates ──→ DriverService (stores Drivers)
    └── creates ──→ RideService
                      │ injects
                      ├──→ DriverService
                      ├──→ NearestDriverStrategy  (swappable)
                      └──→ DefaultFareStrategy     (swappable)

  requestRide()
    Rider ──ref──→ Ride (REQUESTED)
                    │ assignDriver()
                    └──→ Ride (ASSIGNED) ──ref──→ Driver

  completeRide()
                    Ride (ASSIGNED)
                      │ complete(FareReceipt)
                      └──◆ FareReceipt  ← composed here, owned by Ride
                    Ride (COMPLETED)
```
