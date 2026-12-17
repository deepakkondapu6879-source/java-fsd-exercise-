import java.util.ArrayList;
import java.util.List;

/**
 * A full day of rides in Chennai: worked fare examples, a simulated day,
 * and a ledger check at the end.
 *
 *   java SimulatedDay      (Main runs it too)
 */
public class SimulatedDay {

    /** Prints the fare maths by hand next to what the code returns. */
    static void workedExamples() {
        System.out.println("=== Worked examples ===");
        Vehicle bike = new Bike("TN01AA0001");
        Vehicle auto = new Auto("TN01AA0002");
        Vehicle cab = new Cab("TN01AA0003");
        PricingPolicy peak = new PeakHourPricing();

        System.out.println("1) Auto, 10 km, standard hours");
        System.out.printf("   by hand : 30 + 10 x 15 = 180.00%n   by code : %.2f%n", auto.calculateFare(10));

        System.out.println("2) Auto, 10 km, 9 AM (peak x1.5)");
        System.out.printf("   by hand : 180 x 1.5 = 270.00%n   by code : %.2f%n",
                auto.calculateFare(10) * peak.multiplierFor(9));

        System.out.println("3) Bike, 1 km (below minimum)");
        System.out.printf("   by hand : 15 + 1 x 7 = 22 -> minimum Rs.30 applies = 30.00%n   by code : %.2f%n",
                bike.calculateFare(1));

        System.out.println("4) Cab, 20 km, 2 AM (late night x1.25)");
        System.out.printf("   by hand : (50 + 20 x 18) x 1.25 = 410 x 1.25 = 512.50%n   by code : %.2f%n",
                cab.calculateFare(20) * peak.multiplierFor(2));

        double km = Location.CENTRAL.distanceTo(Location.AIRPORT);
        System.out.println("5) Cab, Central -> Airport, " + String.format("%.2f", km) + " km, 2 PM (off-peak)");
        System.out.printf("   by hand : 50 + %.2f x 18 = %.2f%n   by code : %.2f%n",
                km, 50 + km * 18, cab.calculateFare(km));
        System.out.println();
    }

    private static void ride(RideService app, Rider rider, Location from, Location to,
                             VehicleType type, int hour, PaymentMethod pay, int stars) {
        try {
            Ride r = app.requestRide(rider, from, to, type, hour);
            app.startRide(r);
            try {
                app.completeRide(r, pay);
            } catch (InsufficientBalanceException e) {
                System.out.printf("%02d:00  %-7s wallet declined (%s) -> paying cash on the same ride%n",
                        hour, rider.getName(), e.getMessage());
                pay = new CashPayment();
                app.completeRide(r, pay);
            }
            app.rateDriver(r, stars);
            System.out.printf("%02d:00  %-6s %-5s %s -> %s | Rs.%.2f (%s, driver %s)%n",
                    hour, rider.getName(), type, from, to, r.getFare(), pay.getName(), r.getDriver().getName());
        } catch (RideException e) {
            System.out.printf("%02d:00  %-7s %-6s could not be completed: %s%n",
                    hour, rider.getName(), type, e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        workedExamples();

        System.out.println("=== Simulated day ===");
        RideService app = new RideService(new PeakHourPricing());

        List<Rider> riders = new ArrayList<>();
        riders.add(new Rider("R1", "Priya", "9876543210", 2000));
        riders.add(new Rider("R2", "Arun", "9000000001", 600));
        riders.add(new Rider("R3", "Divya", "9222222222", 3000));
        riders.add(new Rider("R4", "Kumar", "9333333333", 100));
        for (Rider r : riders) app.registerRider(r);

        app.registerDriver(new Driver("D1", "Murugan", "9123456780", new Auto("TN09AB1234"), Location.T_NAGAR));
        app.registerDriver(new Driver("D2", "Karthik", "9988776655", new Cab("TN10CD5678"), Location.GUINDY));
        app.registerDriver(new Driver("D3", "Selvam", "9090909090", new Bike("TN22EF4321"), Location.ADYAR));
        app.registerDriver(new Driver("D4", "Ravi", "9876501234", new Auto("TN11GH2468"), Location.ANNA_NAGAR));

        Rider priya = riders.get(0), arun = riders.get(1), divya = riders.get(2), kumar = riders.get(3);

        ride(app, priya, Location.T_NAGAR, Location.CENTRAL, VehicleType.AUTO, 9, new WalletPayment(), 5);
        ride(app, divya, Location.GUINDY, Location.AIRPORT, VehicleType.CAB, 10, new WalletPayment(), 4);
        ride(app, arun, Location.ADYAR, Location.T_NAGAR, VehicleType.BIKE, 13, new CashPayment(), 5);
        ride(app, kumar, Location.ANNA_NAGAR, Location.SHOLINGANALLUR, VehicleType.AUTO, 14, new WalletPayment(), 3); // wallet too small -> cash
        ride(app, priya, Location.CENTRAL, Location.ADYAR, VehicleType.CAB, 18, new WalletPayment(), 5);
        ride(app, arun, Location.T_NAGAR, Location.GUINDY, VehicleType.AUTO, 19, new WalletPayment(), 4);
        ride(app, divya, Location.AIRPORT, Location.CENTRAL, VehicleType.BIKE, 22, new CashPayment(), 5);         
        ride(app, priya, Location.ADYAR, Location.CENTRAL, VehicleType.CAB, 23, new WalletPayment(), 5);

        // A cancelled ride must not touch the books.
        Ride cancelled = app.requestRide(divya, Location.T_NAGAR, Location.AIRPORT, VehicleType.AUTO, 15);
        app.cancelRide(cancelled);
        System.out.println("15:00  Divya   AUTO   booked and cancelled (no charge)");

        System.out.println();
        app.printLedger();
        if (!app.booksBalanced()) System.exit(1);
    }
}
