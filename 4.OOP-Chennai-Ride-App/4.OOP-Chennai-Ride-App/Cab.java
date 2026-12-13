public class Cab extends Vehicle {
    public Cab(String registrationNumber) { super(registrationNumber, 4); }

    @Override public VehicleType getType()   { return VehicleType.CAB; }
    @Override protected double getBaseFare() { return 50; }
    @Override protected double getRatePerKm(){ return 18; }
    @Override protected double getMinimumFare() { return 100; }
}
