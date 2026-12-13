public class StandardPricing implements PricingPolicy {
    @Override public double multiplierFor(int hourOfDay) { return 1.0; }
    @Override public String getName() { return "Standard"; }
}
