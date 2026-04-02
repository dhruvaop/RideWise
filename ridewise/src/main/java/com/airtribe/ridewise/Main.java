package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.*;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.strategy.*;

import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point — console-driven demonstration of RideWise.
 * <p>
 * Responsibilities here are intentionally limited to:
 *   1. Wiring dependencies (poor man's DI container)
 *   2. Driving the menu loop
 *   3. Reading / validating user input
 *   4. Delegating every action to the service layer
 * <p>
 * No business logic lives here. Law of Demeter: Main talks only to the three
 * service objects it owns — never to their internal collaborators.
 */
public class Main {

    // ── Separator constant ───────────────────────────────────────────────────
    private static final String SEP  = "─".repeat(55);
    private static final String DSEP = "═".repeat(55);

    // ── Services (wired once at startup) ─────────────────────────────────────
    private final RiderService  riderService;
    private final DriverService driverService;
    private final RideService   rideService;

    private final Scanner scanner = new Scanner(System.in);

    // ── Constructor — dependency wiring ──────────────────────────────────────
    public Main() {
        riderService  = new RiderService();
        driverService = new DriverService();

        // Default strategies injected at startup — swappable at runtime via menu
        rideService = new RideService(
            driverService,
            new NearestDriverStrategy(),
            new DefaultFareStrategy()
        );
    }

    // ── Program entry ────────────────────────────────────────────────────────
    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        printBanner();
        seedDemoData();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1  -> addRider();
                case 2  -> addDriver();
                case 3  -> viewAvailableDrivers();
                case 4  -> requestRide();
                case 5  -> completeRide();
                case 6  -> cancelRide();
                case 7  -> viewAllRides();
                case 8  -> changeStrategies();
                case 9  -> viewCurrentStrategies();
                case 0  -> { running = false; println("👋  Goodbye!"); }
                default -> println("⚠  Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    // ── Menu actions ─────────────────────────────────────────────────────────

    private void addRider() {
        printHeader("➕  Register New Rider");
        String name = readString("Rider name         : ");
        double x    = readDouble("Location X (0–100) : ");
        double y    = readDouble("Location Y (0–100) : ");

        Rider rider = riderService.registerRider(name, x, y);
        println("✅  Rider registered → " + rider);
    }

    private void addDriver() {
        printHeader("➕  Register New Driver");
        String name = readString("Driver name        : ");
        double x    = readDouble("Location X (0–100) : ");
        double y    = readDouble("Location Y (0–100) : ");

        println("Vehicle types: 1=BIKE  2=AUTO  3=CAR");
        int v = readInt("Select vehicle type: ");
        VehicleType vt = switch (v) {
            case 1  -> VehicleType.BIKE;
            case 2  -> VehicleType.AUTO;
            case 3  -> VehicleType.CAR;
            default -> { println("⚠  Unknown type — defaulting to CAR"); yield VehicleType.CAR; }
        };

        Driver driver = driverService.registerDriver(name, x, y, vt);
        println("✅  Driver registered → " + driver);
    }

    private void viewAvailableDrivers() {
        printHeader("🚗  Available Drivers");
        List<Driver> drivers = driverService.getAvailableDrivers();
        if (drivers.isEmpty()) {
            println("  (no drivers currently available)");
        } else {
            drivers.forEach(d -> println("  • " + d));
        }
    }

    private void requestRide() {
        printHeader("🛎  Request a Ride");

        // Show registered riders so the user can pick one
        Collection<Rider> riders = riderService.getAllRiders();
        if (riders.isEmpty()) { println("⚠  No riders registered yet."); return; }
        println("Registered riders:");
        riders.forEach(r -> println("  " + r.getId() + " → " + r.getName() + " @ " + r.getLocation()));

        String riderId = readString("Enter Rider ID     : ").toUpperCase();
        double distance = readDouble("Distance (km)      : ");

        try {
            Rider rider = riderService.getRiderById(riderId);
            Ride  ride  = rideService.requestRide(rider, distance);
            println("✅  Ride requested!");
            println("   " + ride);
            println("   Driver assigned: " + ride.getDriver().getName()
                    + " [" + ride.getDriver().getVehicleType() + "]"
                    + " @ " + ride.getDriver().getCurrentLocation());
        } catch (IllegalArgumentException e) {
            println("⚠  " + e.getMessage());
        } catch (NoDriverAvailableException e) {
            println("❌  " + e.getMessage());
        }
    }

    private void completeRide() {
        printHeader("✔  Complete a Ride");
        showAssignedRides();

        String rideId = readString("Enter Ride ID      : ").toUpperCase();
        try {
            FareReceipt receipt = rideService.completeRide(rideId);
            println("✅  Ride completed!");
            println("   " + receipt);
        } catch (IllegalArgumentException | IllegalStateException e) {
            println("⚠  " + e.getMessage());
        }
    }

    private void cancelRide() {
        printHeader("✖  Cancel a Ride");
        showAssignedRides();

        String rideId = readString("Enter Ride ID      : ").toUpperCase();
        try {
            rideService.cancelRide(rideId);
            println("✅  Ride " + rideId + " cancelled.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            println("⚠  " + e.getMessage());
        }
    }

    private void viewAllRides() {
        printHeader("📋  All Rides");
        Collection<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            println("  (no rides yet)");
            return;
        }
        rides.forEach(r -> {
            println("  " + r);
            if (r.getFareReceipt() != null) {
                println("    └─ " + r.getFareReceipt());
            }
        });
    }

    private void changeStrategies() {
        printHeader("⚙  Change Active Strategies");

        println("─── Matching Strategy ───────────────────────────────");
        println("  1. Nearest Driver  (current default)");
        println("  2. Least Active Driver");
        int m = readInt("Select matching strategy (0 to keep current): ");
        if      (m == 1) { rideService.setMatchingStrategy(new NearestDriverStrategy());      println("✅  Switched to NearestDriverStrategy."); }
        else if (m == 2) { rideService.setMatchingStrategy(new LeastActiveDriverStrategy()); println("✅  Switched to LeastActiveDriverStrategy."); }

        println("");
        println("─── Fare Strategy ───────────────────────────────────");
        println("  1. Default Fare   (BIKE ₹8/km · AUTO ₹12/km · CAR ₹16/km)");
        println("  2. Peak Hour Fare (1.5× surge during 08–10 & 17–20)");
        int f = readInt("Select fare strategy (0 to keep current): ");
        if      (f == 1) { rideService.setFareStrategy(new DefaultFareStrategy());    println("✅  Switched to DefaultFareStrategy."); }
        else if (f == 2) { rideService.setFareStrategy(new PeakHourFareStrategy()); println("✅  Switched to PeakHourFareStrategy."); }
    }

    private void viewCurrentStrategies() {
        printHeader("ℹ  Active Strategies");
        println("  Matching : " + rideService.getMatchingStrategy());
        println("  Fare     : " + rideService.getFareStrategy().strategyName());
    }

    // ── Helper: show only ASSIGNED rides ─────────────────────────────────────
    private void showAssignedRides() {
        List<Ride> assigned = rideService.getRidesByStatus(RideStatus.ASSIGNED);
        if (assigned.isEmpty()) {
            println("  (no rides in ASSIGNED state)");
        } else {
            println("Currently ASSIGNED rides:");
            assigned.forEach(r -> println("  " + r));
        }
    }

    // ── Seed data for quick demo ──────────────────────────────────────────────
    private void seedDemoData() {
        println("🔧  Seeding demo data...");
        riderService.registerRider("Arjun",   2, 3);
        riderService.registerRider("Priya",   8, 7);
        riderService.registerRider("Dhruva",  5, 5);

        driverService.registerDriver("Rajan",   1, 2, VehicleType.CAR);
        driverService.registerDriver("Meena",   9, 8, VehicleType.AUTO);
        driverService.registerDriver("Kabir",   5, 6, VehicleType.BIKE);
        driverService.registerDriver("Shalini", 3, 4, VehicleType.CAR);
        println("   3 riders and 4 drivers registered.\n");
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println(DSEP);
        System.out.println("     🚖  R I D E W I S E  —  Ride Sharing System");
        System.out.println("       Console LLD Demo  |  Strategy + SOLID");
        System.out.println(DSEP);
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println(SEP);
        System.out.println("  MAIN MENU");
        System.out.println(SEP);
        System.out.println("  1. Add Rider");
        System.out.println("  2. Add Driver");
        System.out.println("  3. View Available Drivers");
        System.out.println("  4. Request Ride");
        System.out.println("  5. Complete Ride");
        System.out.println("  6. Cancel Ride");
        System.out.println("  7. View All Rides");
        System.out.println("  8. Change Strategies");
        System.out.println("  9. View Active Strategies");
        System.out.println("  0. Exit");
        System.out.println(SEP);
    }

    private void printHeader(String title) {
        System.out.println(SEP);
        System.out.println("  " + title);
        System.out.println(SEP);
    }

    private void println(String msg)  { System.out.println(msg); }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("⚠  Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val < 0) { System.out.println("⚠  Value must be non-negative."); continue; }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("⚠  Please enter a valid number.");
            }
        }
    }
}
