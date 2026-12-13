/**
 * One trip from pickup to drop. Guards its own status changes.
 */
public class Ride {
    private final String id;
    private final Rider rider;
    private final Driver driver;
    private final Location pickup;
    private final Location drop;
    private final double distanceKm;
    private final double fare;
    private RideStatus status = RideStatus.REQUESTED;
    private PaymentMethod paymentMethod;
    private boolean rated;

    Ride(String id, Rider rider, Driver driver, Location pickup, Location drop, double fare) {
        this.id = id;
        this.rider = rider;
        this.driver = driver;
        this.pickup = pickup;
        this.drop = drop;
        this.distanceKm = pickup.distanceTo(drop);
        this.fare = fare;
    }

    public String getId()          { return id; }
    public Rider getRider()        { return rider; }
    public Driver getDriver()      { return driver; }
    public Location getPickup()    { return pickup; }
    public Location getDrop()      { return drop; }
    public double getDistanceKm()  { return distanceKm; }
    public double getFare()        { return fare; }
    public RideStatus getStatus()  { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public boolean isRated()       { return rated; }

    void markRated() { rated = true; }
    void setPaymentMethod(PaymentMethod p) { this.paymentMethod = p; }

    void moveTo(RideStatus next) throws InvalidRideStateException {
        if (!status.canMoveTo(next)) {
            throw new InvalidRideStateException("Ride " + id + " cannot go from " + status + " to " + next);
        }
        status = next;
    }

    @Override
    public String toString() {
        return String.format("Ride %s: %s -> %s | %s | %.1f km | Rs.%.2f | %s",
                id, pickup, drop, driver.getVehicle(), distanceKm, fare, status);
    }
}
