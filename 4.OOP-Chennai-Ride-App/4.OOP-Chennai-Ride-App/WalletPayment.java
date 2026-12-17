public class WalletPayment implements PaymentMethod {
    @Override
    public void pay(Rider rider, double amount) throws InsufficientBalanceException {
        rider.deduct(amount);
    }

    @Override public String getName() { return "Wallet"; }
}
