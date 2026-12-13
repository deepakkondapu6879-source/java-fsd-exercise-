/**
 * Strategy interface: lets the app change pricing without changing Ride code.
 */
public interface PricingPolicy {
    /** Multiplier applied to the vehicle's normal fare. */
    double multiplierFor(int hourOfDay);

    String getName();
}
