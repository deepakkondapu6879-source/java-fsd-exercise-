public class CashPayment implements PaymentMethod {
    @Override
    public void pay(Rider rider, double amount) {
        // Cash is handed to the driver directly; nothing to deduct.
    }

    @Override public String getName() { return "Cash"; }
}
