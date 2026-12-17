/**
 * Self-checking test for the Chennai Ride App. No libraries needed.
 *
 *   javac *.java
 *   java SelfCheck
 *
 * Prints PASS/FAIL for every check and exits with code 1 if anything fails.
 */
public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static boolean near(double a, double b, double eps) {
        return Math.abs(a - b) <= eps;
    }

    private interface Risky { void run() throws Exception; }

    private static boolean throwsA(Class<? extends Exception> type, Risky r) {
        try {
            r.run();
            return false;
        } catch (Exception e) {
            return type.isInstance(e);
        }
    }

    private static RideService newApp(PricingPolicy policy, Rider rider) {
        RideService app = new RideService(policy);
        app.registerRider(rider);
        app.registerDriver(new Driver("D1", "Murugan", "9123456780", new Auto("TN09AB1234"), Location.T_NAGAR));
        app.registerDriver(new Driver("D2", "Karthik", "9988776655", new Auto("TN10CD5678"), Location.ANNA_NAGAR));
        app.registerDriver(new Driver("D3", "Selvam", "9090909090", new Cab("TN22EF4321"), Location.GUINDY));
        return app;
    }

    public static void main(String[] args) throws Exception {
        // ---- Location ----
        double d = Location.CENTRAL.distanceTo(Location.AIRPORT);
        check("Central -> Airport straight-line is roughly 13-17 km", d > 13 && d < 17);
        check("Distance is symmetric",
                near(Location.ADYAR.distanceTo(Location.GUINDY), Location.GUINDY.distanceTo(Location.ADYAR), 1e-9));
        check("Distance to self is 0", near(Location.ADYAR.distanceTo(Location.ADYAR), 0, 1e-9));
        check("Bad latitude rejected", throwsA(IllegalArgumentException.class, () -> new Location("X", 100, 80)));

        // ---- Encapsulation / validation ----
        check("Bad phone rejected",
                throwsA(IllegalArgumentException.class, () -> new Rider("R0", "A", "12345", 0)));
        check("Blank name rejected",
                throwsA(IllegalArgumentException.class, () -> new Rider("R0", " ", "9876543210", 0)));
        check("Bad TN plate rejected",
                throwsA(IllegalArgumentException.class, () -> new Auto("KA01AB1234")));

        // ---- Inheritance + polymorphism ----
        Person[] people = {
            new Rider("R1", "Priya", "9876543210", 100),
            new Driver("D9", "Ravi", "9876501234", new Bike("TN01XY0001"), Location.ADYAR)
        };
        check("Polymorphic getRole()", people[0].getRole().equals("Rider") && people[1].getRole().equals("Driver"));

        Vehicle[] fleet = { new Bike("TN01AA0001"), new Auto("TN01AA0002"), new Cab("TN01AA0003") };
        check("Same distance, different fares per vehicle (Bike < Auto < Cab)",
                fleet[0].calculateFare(10) < fleet[1].calculateFare(10)
                        && fleet[1].calculateFare(10) < fleet[2].calculateFare(10));
        check("Auto fare for 10 km = 30 + 10*15 = 180", near(fleet[1].calculateFare(10), 180, 1e-9));
        check("Minimum fare applies on tiny trips", near(fleet[1].calculateFare(0.1), 50, 1e-9));
        check("Vehicle seats: bike 1, auto 3, cab 4",
                fleet[0].getSeats() == 1 && fleet[1].getSeats() == 3 && fleet[2].getSeats() == 4);
        check("Negative distance rejected",
                throwsA(IllegalArgumentException.class, () -> fleet[0].calculateFare(-1)));

        // ---- Pricing strategy (interface) ----
        PricingPolicy peak = new PeakHourPricing();
        PricingPolicy std = new StandardPricing();
        check("Peak multiplier 9 AM = 1.5", near(peak.multiplierFor(9), 1.5, 1e-9));
        check("Peak multiplier 6 PM = 1.5", near(peak.multiplierFor(18), 1.5, 1e-9));
        check("Late night multiplier = 1.25", near(peak.multiplierFor(2), 1.25, 1e-9));
        check("Off-peak multiplier 2 PM = 1.0", near(peak.multiplierFor(14), 1.0, 1e-9));
        check("Standard pricing always 1.0", near(std.multiplierFor(9), 1.0, 1e-9));

        // ---- Ride flow ----
        Rider priya = new Rider("R1", "Priya", "9876543210", 1000);
        RideService app = newApp(std, priya);

        Ride ride = app.requestRide(priya, Location.T_NAGAR, Location.AIRPORT, VehicleType.AUTO, 14);
        check("Nearest auto driver is picked (Murugan at T Nagar)", ride.getDriver().getId().equals("D1"));
        check("Ride is ACCEPTED after matching", ride.getStatus() == RideStatus.ACCEPTED);
        check("Matched driver becomes unavailable", !ride.getDriver().isAvailable());
        check("Fare matches vehicle formula",
                near(ride.getFare(), Math.round(new Auto("TN01AA0009").calculateFare(ride.getDistanceKm()) * 100) / 100.0, 0.01));

        check("Cannot complete a ride that has not started",
                throwsA(InvalidRideStateException.class, () -> app.completeRide(ride, new CashPayment())));

        app.startRide(ride);
        check("Ride is STARTED", ride.getStatus() == RideStatus.STARTED);
        check("Cannot cancel a started ride",
                throwsA(InvalidRideStateException.class, () -> app.cancelRide(ride)));

        double before = priya.getWalletBalance();
        app.completeRide(ride, new WalletPayment());
        check("Ride is COMPLETED", ride.getStatus() == RideStatus.COMPLETED);
        check("Wallet reduced by exactly the fare", near(before - priya.getWalletBalance(), ride.getFare(), 1e-9));
        check("Driver earnings credited", near(ride.getDriver().getEarnings(), ride.getFare(), 1e-9));
        check("Driver is free again at the drop location",
                ride.getDriver().isAvailable() && ride.getDriver().getCurrentLocation().equals(Location.AIRPORT));
        check("Ride stored in rider history", priya.getRideHistory().size() == 1);
        check("Rider history is read-only",
                throwsA(UnsupportedOperationException.class, () -> priya.getRideHistory().clear()));

        app.rateDriver(ride, 4);
        check("Rating updates average", near(ride.getDriver().getAverageRating(), 4.0, 1e-9));
        check("Cannot rate twice", throwsA(RideException.class, () -> app.rateDriver(ride, 5)));
        check("Invalid star rating rejected",
                throwsA(IllegalArgumentException.class, () -> ride.getDriver().addRating(6)));

        // ---- Cancel flow ----
        Ride second = app.requestRide(priya, Location.ANNA_NAGAR, Location.CENTRAL, VehicleType.AUTO, 14);
        app.cancelRide(second);
        check("Cancelled ride status", second.getStatus() == RideStatus.CANCELLED);
        check("Driver released after cancel", second.getDriver().isAvailable());
        check("Cannot start a cancelled ride",
                throwsA(InvalidRideStateException.class, () -> app.startRide(second)));

        // ---- Payments ----
        Rider poor = new Rider("R2", "Arun", "9000000001", 10);
        app.registerRider(poor);
        Ride third = app.requestRide(poor, Location.T_NAGAR, Location.SHOLINGANALLUR, VehicleType.AUTO, 14);
        app.startRide(third);
        check("Insufficient wallet balance throws",
                throwsA(InsufficientBalanceException.class, () -> app.completeRide(third, new WalletPayment())));
        check("Failed payment leaves ride STARTED", third.getStatus() == RideStatus.STARTED);
        app.completeRide(third, new CashPayment());
        check("Cash payment works and does not touch the wallet",
                third.getStatus() == RideStatus.COMPLETED && near(poor.getWalletBalance(), 10, 1e-9));

        // ---- Errors ----
        check("No cab free -> NoDriverAvailableException", throwsA(NoDriverAvailableException.class, () -> {
            Ride r = app.requestRide(priya, Location.ADYAR, Location.CENTRAL, VehicleType.CAB, 14);
            app.requestRide(priya, Location.ADYAR, Location.CENTRAL, VehicleType.CAB, 14);
        }));
        check("No bikes registered -> NoDriverAvailableException",
                throwsA(NoDriverAvailableException.class,
                        () -> app.requestRide(priya, Location.ADYAR, Location.CENTRAL, VehicleType.BIKE, 14)));
        check("Same pickup and drop rejected",
                throwsA(RideException.class,
                        () -> app.requestRide(priya, Location.ADYAR, Location.ADYAR, VehicleType.AUTO, 14)));
        check("Unregistered rider rejected", throwsA(RideException.class, () -> app.requestRide(
                new Rider("RX", "Ghost", "9111111111", 0), Location.ADYAR, Location.CENTRAL, VehicleType.AUTO, 14)));
        check("Duplicate rider registration rejected",
                throwsA(IllegalArgumentException.class, () -> app.registerRider(priya)));

        // ---- Surge pricing end to end ----
        Rider r3 = new Rider("R3", "Divya", "9222222222", 5000);
        RideService peakApp = newApp(peak, r3);
        double offPeak = peakApp.estimateFare(VehicleType.CAB, Location.CENTRAL, Location.AIRPORT, 14);
        double rush = peakApp.estimateFare(VehicleType.CAB, Location.CENTRAL, Location.AIRPORT, 9);
        check("Rush-hour cab fare is 1.5x off-peak", near(rush, offPeak * 1.5, 0.02));
        Ride surge = peakApp.requestRide(r3, Location.CENTRAL, Location.AIRPORT, VehicleType.CAB, 9);
        check("Ride uses surge fare", near(surge.getFare(), rush, 0.02));

        // ---- RideStatus ----
        check("RideStatus: COMPLETED is final", !RideStatus.COMPLETED.canMoveTo(RideStatus.CANCELLED));
        check("RideStatus: REQUESTED -> ACCEPTED allowed", RideStatus.REQUESTED.canMoveTo(RideStatus.ACCEPTED));

        // ---- Ledger ----
        check("Ledger: books balanced after the checks above", app.booksBalanced());
        check("Ledger: rider payments = driver earnings",
                near(app.getTotalCollected(), app.getTotalDriverEarnings(), 0.01));
        check("Ledger: rider payments = sum of completed fares",
                near(app.getTotalCollected(), app.getCompletedFareTotal(), 0.01));
        check("Ledger: cancelled ride adds no money",
                near(app.getTotalCollected(), ride.getFare() + third.getFare(), 0.01));
        check("Ledger: wallet vs cash split is tracked",
                near(priya.getWalletPaid(), ride.getFare(), 0.01) && near(poor.getCashPaid(), third.getFare(), 0.01));
        check("Ledger: failed wallet payment is not counted", near(poor.getWalletPaid(), 0, 1e-9));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
        System.out.println("ALL CHECKS PASSED");
    }
}
