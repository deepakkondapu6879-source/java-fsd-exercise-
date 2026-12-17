/**
 * Abstract vehicle. Subclasses supply their own pricing (polymorphism).
 */
public abstract class Vehicle {
    private final String registrationNumber;
    private final int seats;

    protected Vehicle(String registrationNumber, int seats) {
        // Tamil Nadu plates look like TN09AB1234
        if (registrationNumber == null || !registrationNumber.matches("TN[0-9]{2}[A-Z]{1,2}[0-9]{4}")) {
            throw new IllegalArgumentException("Invalid TN registration number: " + registrationNumber);
        }
        if (seats < 1) throw new IllegalArgumentException("seats must be >= 1");
        this.registrationNumber = registrationNumber;
        this.seats = seats;
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public int getSeats()                 { return seats; }

    public abstract VehicleType getType();
    protected abstract double getBaseFare();
    protected abstract double getRatePerKm();
    protected abstract double getMinimumFare();

    /** Template method: shared formula, vehicle-specific numbers. */
    public double calculateFare(double distanceKm) {
        if (distanceKm < 0) throw new IllegalArgumentException("distance cannot be negative");
        double fare = getBaseFare() + distanceKm * getRatePerKm();
        return Math.max(fare, getMinimumFare());
    }

    @Override
    public String toString() {
        return getType() + "(" + registrationNumber + ")";
    }
}
