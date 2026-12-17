import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The "brain" of the app: registers people, matches riders with drivers and runs rides.
 */
public class RideService {
    private final Map<String, Rider> riders = new HashMap<>();
    private final Map<String, Driver> drivers = new HashMap<>();
    private final Map<String, Ride> rides = new HashMap<>();
    private PricingPolicy pricingPolicy;
    private int rideCounter = 0;

    public RideService(PricingPolicy pricingPolicy) {
        setPricingPolicy(pricingPolicy);
    }

    public final void setPricingPolicy(PricingPolicy policy) {
        if (policy == null) throw new IllegalArgumentException("pricing policy is required");
        this.pricingPolicy = policy;
    }

    public PricingPolicy getPricingPolicy() { return pricingPolicy; }

    // ---- registration ----------------------------------------------------

    public void registerRider(Rider rider) {
        if (riders.containsKey(rider.getId())) {
            throw new IllegalArgumentException("Rider already registered: " + rider.getId());
        }
        riders.put(rider.getId(), rider);
    }

    public void registerDriver(Driver driver) {
        if (drivers.containsKey(driver.getId())) {
            throw new IllegalArgumentException("Driver already registered: " + driver.getId());
        }
        drivers.put(driver.getId(), driver);
    }

    public List<Driver> getAvailableDrivers(VehicleType type) {
        List<Driver> result = new ArrayList<>();
        for (Driver d : drivers.values()) {
            if (d.isAvailable() && d.getVehicle().getType() == type) result.add(d);
        }
        return result;
    }

    // ---- fare ------------------------------------------------------------

    /** Fare estimate for a vehicle type, at a given hour of the day. */
    public double estimateFare(VehicleType type, Location from, Location to, int hour) {
        Vehicle sample = sampleVehicle(type);
        double base = sample.calculateFare(from.distanceTo(to));
        return round2(base * pricingPolicy.multiplierFor(hour));
    }

    private Vehicle sampleVehicle(VehicleType type) {
        switch (type) {
            case BIKE: return new Bike("TN01AA0001");
            case AUTO: return new Auto("TN01AA0001");
            default:   return new Cab("TN01AA0001");
        }
    }

    // ---- ride life cycle -------------------------------------------------

    public Ride requestRide(Rider rider, Location pickup, Location drop, VehicleType type)
            throws RideException {
        return requestRide(rider, pickup, drop, type, LocalTime.now().getHour());
    }

    /** Same as above, but with an explicit hour so pricing can be tested. */
    public Ride requestRide(Rider rider, Location pickup, Location drop, VehicleType type, int hour)
            throws RideException {
        if (rider == null || !riders.containsKey(rider.getId())) {
            throw new RideException("Rider is not registered");
        }
        if (pickup.equals(drop)) {
            throw new RideException("Pickup and drop cannot be the same place");
        }

        Driver nearest = null;
        double best = Double.MAX_VALUE;
        for (Driver d : getAvailableDrivers(type)) {
            double dist = d.getCurrentLocation().distanceTo(pickup);
            if (dist < best) {
                best = dist;
                nearest = d;
            }
        }
        if (nearest == null) {
            throw new NoDriverAvailableException("No " + type + " available near " + pickup);
        }

        double fare = round2(nearest.getVehicle().calculateFare(pickup.distanceTo(drop))
                * pricingPolicy.multiplierFor(hour));

        String id = "R" + (++rideCounter);
        Ride ride = new Ride(id, rider, nearest, pickup, drop, fare);
        rides.put(id, ride);

        ride.moveTo(RideStatus.ACCEPTED);
        nearest.setAvailable(false);
        return ride;
    }

    public void startRide(Ride ride) throws InvalidRideStateException {
        ride.moveTo(RideStatus.STARTED);
    }

    public void completeRide(Ride ride, PaymentMethod payment) throws RideException {
        if (ride.getStatus() != RideStatus.STARTED) {
            throw new InvalidRideStateException("Only a started ride can be completed");
        }
        // Take the money first so a failed payment leaves the ride untouched.
        payment.pay(ride.getRider(), ride.getFare());
        ride.getRider().recordPayment(payment.getName(), ride.getFare());
        ride.moveTo(RideStatus.COMPLETED);
        ride.setPaymentMethod(payment);

        Driver driver = ride.getDriver();
        driver.credit(ride.getFare());
        driver.setCurrentLocation(ride.getDrop());
        driver.setAvailable(true);
        ride.getRider().addToHistory(ride);
    }

    public void cancelRide(Ride ride) throws InvalidRideStateException {
        ride.moveTo(RideStatus.CANCELLED);
        ride.getDriver().setAvailable(true);
    }

    public void rateDriver(Ride ride, int stars) throws RideException {
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new InvalidRideStateException("Only completed rides can be rated");
        }
        if (ride.isRated()) {
            throw new RideException("Ride already rated");
        }
        ride.getDriver().addRating(stars);
        ride.markRated();
    }

    // ---- ledger ("the books") ---------------------------------------------

    /** Sum of the fares of every COMPLETED ride. */
    public double getCompletedFareTotal() {
        double total = 0;
        for (Ride r : rides.values()) if (r.getStatus() == RideStatus.COMPLETED) total += r.getFare();
        return round2(total);
    }

    /** Everything riders paid, by wallet and by cash. */
    public double getTotalCollected() {
        double total = 0;
        for (Rider r : riders.values()) total += r.getTotalPaid();
        return round2(total);
    }

    public double getTotalDriverEarnings() {
        double total = 0;
        for (Driver d : drivers.values()) total += d.getEarnings();
        return round2(total);
    }

    /** Books balance when money paid by riders = driver earnings = completed fares. */
    public boolean booksBalanced() {
        double paid = getTotalCollected();
        return Math.abs(paid - getTotalDriverEarnings()) < 0.01
                && Math.abs(paid - getCompletedFareTotal()) < 0.01;
    }

    public void printLedger() {
        double wallet = 0, cash = 0;
        for (Rider r : riders.values()) { wallet += r.getWalletPaid(); cash += r.getCashPaid(); }
        System.out.println("---- Ledger ----");
        System.out.printf("Paid by wallet           : Rs.%9.2f%n", wallet);
        System.out.printf("Paid by cash             : Rs.%9.2f%n", cash);
        System.out.printf("Total paid by riders     : Rs.%9.2f%n", getTotalCollected());
        System.out.printf("Total driver earnings    : Rs.%9.2f%n", getTotalDriverEarnings());
        System.out.printf("Sum of completed fares   : Rs.%9.2f%n", getCompletedFareTotal());
        System.out.println("Books balanced: " + (booksBalanced() ? "YES" : "NO"));
    }

    public Ride getRide(String id) { return rides.get(id); }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
