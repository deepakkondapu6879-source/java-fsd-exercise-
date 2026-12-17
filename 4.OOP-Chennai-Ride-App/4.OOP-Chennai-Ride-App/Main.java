/**
 * Small demo of the Chennai Ride App.
 * Run:  java Main
 */
public class Main {
    public static void main(String[] args) throws Exception {
        RideService app = new RideService(new PeakHourPricing());

        Rider priya = new Rider("RD1", "Priya", "9876543210", 500);
        app.registerRider(priya);

        app.registerDriver(new Driver("DR1", "Murugan", "9123456780", new Auto("TN09AB1234"), Location.T_NAGAR));
        app.registerDriver(new Driver("DR2", "Karthik", "9988776655", new Cab("TN10CD5678"), Location.GUINDY));
        app.registerDriver(new Driver("DR3", "Selvam", "9090909090", new Bike("TN22EF4321"), Location.ADYAR));

        System.out.println("Fare estimates, Chennai Central -> Airport at 9 AM (peak):");
        for (VehicleType t : VehicleType.values()) {
            System.out.printf("  %-5s Rs.%.2f%n", t, app.estimateFare(t, Location.CENTRAL, Location.AIRPORT, 9));
        }

        Ride ride = app.requestRide(priya, Location.T_NAGAR, Location.AIRPORT, VehicleType.AUTO, 14);
        System.out.println("\n" + ride);
        System.out.println("Driver: " + ride.getDriver());

        app.startRide(ride);
        app.completeRide(ride, new WalletPayment());
        app.rateDriver(ride, 5);

        System.out.println("\nAfter the trip:");
        System.out.println("  " + ride);
        System.out.printf("  Priya's wallet: Rs.%.2f%n", priya.getWalletBalance());
        System.out.printf("  Murugan's earnings: Rs.%.2f, rating %.1f%n",
                ride.getDriver().getEarnings(), ride.getDriver().getAverageRating());

        System.out.println();
        app.printLedger();

        System.out.println();
        SimulatedDay.main(args);
    }
}
