/**
 * A driver who owns exactly one vehicle.
 */
public class Driver extends Person {
    private final Vehicle vehicle;
    private Location currentLocation;
    private boolean available = true;
    private int ratingCount;
    private int ratingTotal;
    private double earnings;

    public Driver(String id, String name, String phone, Vehicle vehicle, Location currentLocation) {
        super(id, name, phone);
        if (vehicle == null) throw new IllegalArgumentException("vehicle is required");
        if (currentLocation == null) throw new IllegalArgumentException("location is required");
        this.vehicle = vehicle;
        this.currentLocation = currentLocation;
    }

    @Override
    public String getRole() { return "Driver"; }

    public Vehicle getVehicle()            { return vehicle; }
    public Location getCurrentLocation()   { return currentLocation; }
    public void setCurrentLocation(Location l) { this.currentLocation = l; }
    public boolean isAvailable()           { return available; }
    public void setAvailable(boolean a)    { this.available = a; }
    public double getEarnings()            { return earnings; }

    void credit(double amount) { earnings += amount; }

    public void addRating(int stars) {
        if (stars < 1 || stars > 5) throw new IllegalArgumentException("Rating must be 1-5");
        ratingCount++;
        ratingTotal += stars;
    }

    /** Average rating; new drivers start at 5.0. */
    public double getAverageRating() {
        return ratingCount == 0 ? 5.0 : (double) ratingTotal / ratingCount;
    }
}
