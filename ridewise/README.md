# 🚖 RideWise — Console-Based Ride-Sharing System

A simplified Uber/Ola-style ride-sharing system built entirely in Java, demonstrating
high-quality **Low-Level Design (LLD)** and correct application of design principles
in a clean, console-driven application.

---

## 📌 Project Goals

This project is **not** a production app — it is a deliberate LLD showcase:

| Goal | How it's demonstrated |
|---|---|
| SOLID Principles | Each principle mapped explicitly to a class/interface |
| Strategy Pattern | `RideMatchingStrategy` & `FareStrategy` with hot-swap at runtime |
| Composition over Inheritance | `PeakHourFareStrategy` composes `DefaultFareStrategy` |
| Law of Demeter | Services only call methods on their direct collaborators |
| Low Coupling / High Cohesion | Services communicate only through interfaces |

---

## 🗂️ Project Structure

```
ridewise/
├── pom.xml
├── README.md
├── docs/
│   ├── Requirements.md
│   ├── Class_Model.md
│   ├── SOLID_Reflection.md
│   └── Object_Relationships.md
└── src/main/java/com/airtribe/ridewise/
    ├── Main.java
    ├── model/
    │   ├── Location.java
    │   ├── Rider.java
    │   ├── Driver.java
    │   ├── Ride.java
    │   ├── FareReceipt.java
    │   ├── RideStatus.java
    │   └── VehicleType.java
    ├── strategy/
    │   ├── RideMatchingStrategy.java      ← interface
    │   ├── NearestDriverStrategy.java
    │   ├── LeastActiveDriverStrategy.java
    │   ├── FareStrategy.java              ← interface
    │   ├── DefaultFareStrategy.java
    │   └── PeakHourFareStrategy.java
    ├── service/
    │   ├── RiderService.java
    │   ├── DriverService.java
    │   └── RideService.java
    ├── exception/
    │   └── NoDriverAvailableException.java
    └── util/
        └── IdGenerator.java
```

---

## ⚙️ Prerequisites

| Tool | Version |
|---|---|
| Java | 17+ |
| Maven | 3.8+ |

---

## 🚀 How to Build & Run

```bash
# Clone the repository
git clone https://github.com/<your-username>/ridewise.git
cd ridewise

# Build the project
mvn clean package -q

# Run the application
java -jar target/ridewise.jar
```

---

## 🎮 Console Menu

```
═══════════════════════════════════════════════════════
     🚖  R I D E W I S E  —  Ride Sharing System
       Console LLD Demo  |  Strategy + SOLID
═══════════════════════════════════════════════════════

  MAIN MENU
───────────────────────────────────────────────────────
  1. Add Rider
  2. Add Driver
  3. View Available Drivers
  4. Request Ride
  5. Complete Ride
  6. Cancel Ride
  7. View All Rides
  8. Change Strategies          ← swap matching / fare strategies at runtime
  9. View Active Strategies
  0. Exit
```

Demo data (3 riders, 4 drivers) is seeded automatically on startup.

---

## 🧠 Design Highlights

### Strategy Pattern (OCP + DIP)

```java
// RideService depends only on interfaces — never concrete classes
public RideService(DriverService driverService,
                   RideMatchingStrategy matchingStrategy,
                   FareStrategy fareStrategy) { ... }

// Swap strategies at runtime without touching RideService
rideService.setMatchingStrategy(new LeastActiveDriverStrategy());
rideService.setFareStrategy(new PeakHourFareStrategy());
```

### Composition over Inheritance

```java
// PeakHourFareStrategy delegates base math to DefaultFareStrategy
// — no inheritance, no code duplication
public class PeakHourFareStrategy implements FareStrategy {
    private final FareStrategy base = new DefaultFareStrategy(); // composed
    ...
}
```

### Ride Lifecycle (State Transitions)

```
REQUESTED ──→ ASSIGNED ──→ COMPLETED
                   └──→ CANCELLED
```

---

## 💰 Fare Rates

| Vehicle | Default Rate | Peak Hour (08–10 & 17–20) |
|---|---|---|
| BIKE | ₹8 / km | ₹12 / km |
| AUTO | ₹12 / km | ₹18 / km |
| CAR | ₹16 / km | ₹24 / km |

Minimum fare: ₹30 regardless of distance.

---

## 🧪 Sample Session

```
🔧  Seeding demo data...
   3 riders and 4 drivers registered.

Enter choice: 4         ← Request Ride

Enter Rider ID     : R1
Distance (km)      : 6.5

✅  Ride requested!
   Ride[id=RIDE1, rider=Arjun, driver=Rajan, distance=6.5 km, status=ASSIGNED]
   Driver assigned: Rajan [CAR] @ (1.0, 2.0)

Enter choice: 5         ← Complete Ride

Enter Ride ID      : RIDE1

✅  Ride completed!
   FareReceipt[rideId=RIDE1, amount=₹104.00, strategy=Default, at=02-Apr-2026 14:30:15]
```

---

## 📄 Documentation

| File | Contents |
|---|---|
| `docs/Requirements.md` | Functional & non-functional requirements |
| `docs/Class_Model.md` | Class diagram, relationships, responsibilities |
| `docs/SOLID_Reflection.md` | Per-principle analysis with code references |
| `docs/Object_Relationships.md` | Association vs Composition mapping |

---

## 👤 Author

**Dhruva Bhattacharya**  
Assistant System Engineer / GenAI Engineer — Tata Consultancy Services  
GitHub: [@dhruvaop](https://github.com/dhruvaop)
