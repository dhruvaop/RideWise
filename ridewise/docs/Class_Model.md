# Class Model

## Class Diagram (Text)

```
┌─────────────────────────────────────────────────────────────┐
│                        INTERFACES                           │
├──────────────────────┬──────────────────────────────────────┤
│  RideMatchingStrategy│  FareStrategy                        │
│  ──────────────────  │  ────────────                        │
│  + findDriver(...)   │  + calculateFare(Ride) : double      │
│       : Driver       │  + strategyName()      : String      │
└──────────┬───────────┴──────────────┬───────────────────────┘
           │ implements               │ implements
    ┌──────┴──────┐           ┌───────┴─────────┐
    │  Nearest    │  Least    │  Default        │  PeakHour
    │  Driver     │  Active   │  Fare           │  Fare
    │  Strategy   │  Strategy │  Strategy       │  Strategy
    └─────────────┘           └─────────────────┘
                                                  │ composes
                                           DefaultFareStrategy

┌──────────────────────────────────────────────────────────────┐
│                        SERVICES                              │
├──────────────────┬───────────────────┬───────────────────────┤
│  RiderService    │  DriverService    │  RideService          │
│  ─────────────   │  ─────────────    │  ─────────────        │
│  + register()    │  + register()     │  + requestRide()      │
│  + getById()     │  + getById()      │  + completeRide()     │
│  + getAll()      │  + getAvailable() │  + cancelRide()       │
│                  │  + markUnav...()  │  + getById()          │
│                  │  + markAvail...() │  + getAllRides()       │
└──────────────────┴───────────────────┴───────────────────────┘
        stores                stores          uses ↓
        Rider[]               Driver[]    RideMatchingStrategy
                                          FareStrategy
                                          DriverService

┌──────────────────────────────────────────────────────────────┐
│                         MODELS                               │
├────────────┬────────────┬────────────┬────────────────────────┤
│  Rider     │  Driver    │  Ride      │  FareReceipt           │
│  ────────  │  ────────  │  ────────  │  ───────────           │
│  id        │  id        │  id        │  rideId                │
│  name      │  name      │  rider ──→ │  amount                │
│  location  │  location  │  driver──→ │  pricingStrategy       │
│            │  available │  distance  │  generatedAt           │
│            │  vehType   │  status    │                        │
│            │  completed │  receipt◆  │                        │
│            │  Rides     │            │  ◆ = composed          │
└────────────┴────────────┴────────────┴────────────────────────┘

┌──────────────────────┐   ┌─────────────────┐
│  RideStatus (enum)   │   │ VehicleType(enum)│
│  REQUESTED           │   │ BIKE             │
│  ASSIGNED            │   │ AUTO             │
│  COMPLETED           │   │ CAR              │
│  CANCELLED           │   └─────────────────┘
└──────────────────────┘
```

---

## Responsibilities Summary

| Class / Interface | Package | Responsibility |
|---|---|---|
| `Main` | root | Composition root, menu loop, input handling |
| `Rider` | model | Rider identity + location |
| `Driver` | model | Driver identity, location, availability, vehicle |
| `Ride` | model | Trip aggregate — owns lifecycle transitions |
| `FareReceipt` | model | Immutable receipt value object |
| `RideStatus` | model | Lifecycle state enum |
| `VehicleType` | model | Vehicle category enum |
| `Location` | model | 2D coordinate + distance utility |
| `RideMatchingStrategy` | strategy | Interface — driver selection contract |
| `NearestDriverStrategy` | strategy | Selects geographically nearest driver |
| `LeastActiveDriverStrategy` | strategy | Selects driver with fewest completed rides |
| `FareStrategy` | strategy | Interface — fare calculation contract |
| `DefaultFareStrategy` | strategy | Per-km rate by vehicle type |
| `PeakHourFareStrategy` | strategy | 1.5× surge during peak hours |
| `RiderService` | service | Rider registration and retrieval |
| `DriverService` | service | Driver management and availability |
| `RideService` | service | Ride orchestration via injected strategies |
| `NoDriverAvailableException` | exception | Signals no eligible driver found |
| `IdGenerator` | util | Generates prefixed sequential IDs |
