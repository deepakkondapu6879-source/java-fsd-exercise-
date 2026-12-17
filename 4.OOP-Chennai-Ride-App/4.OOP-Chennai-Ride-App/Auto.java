public class Auto extends Vehicle {
    public Auto(String registrationNumber) { super(registrationNumber, 3); }

    @Override public VehicleType getType()   { return VehicleType.AUTO; }
    @Override protected double getBaseFare() { return 30; }
    @Override protected double getRatePerKm(){ return 15; }
    @Override protected double getMinimumFare() { return 50; }
}
