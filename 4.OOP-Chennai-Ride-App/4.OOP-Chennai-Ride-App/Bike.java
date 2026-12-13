public class Bike extends Vehicle {
    public Bike(String registrationNumber) { super(registrationNumber, 1); }

    @Override public VehicleType getType()   { return VehicleType.BIKE; }
    @Override protected double getBaseFare() { return 15; }
    @Override protected double getRatePerKm(){ return 7; }
    @Override protected double getMinimumFare() { return 30; }
}
