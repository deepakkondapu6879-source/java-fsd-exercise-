/**
 * Surge pricing for Chennai office rush hours (8-11 and 17-21) and late night (23-5).
 */
public class PeakHourPricing implements PricingPolicy {
    @Override
    public double multiplierFor(int hourOfDay) {
        if (hourOfDay < 0 || hourOfDay > 23) throw new IllegalArgumentException("hour must be 0-23");
        if ((hourOfDay >= 8 && hourOfDay < 11) || (hourOfDay >= 17 && hourOfDay < 21)) return 1.5;
        if (hourOfDay >= 23 || hourOfDay < 5) return 1.25;
        return 1.0;
    }

    @Override public String getName() { return "Peak-hour"; }
}
