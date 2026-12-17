import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A passenger. Owns a wallet and a ride history (composition).
 */
public class Rider extends Person {
    private double walletBalance;
    private double walletPaid;
    private double cashPaid;
    private final List<Ride> rideHistory = new ArrayList<>();

    public Rider(String id, String name, String phone, double walletBalance) {
        super(id, name, phone);
        if (walletBalance < 0) throw new IllegalArgumentException("Opening balance cannot be negative");
        this.walletBalance = walletBalance;
    }

    @Override
    public String getRole() { return "Rider"; }

    public double getWalletBalance() { return walletBalance; }

    public void addMoney(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        walletBalance += amount;
    }

    void deduct(double amount) throws InsufficientBalanceException {
        if (amount > walletBalance) {
            throw new InsufficientBalanceException(
                    "Wallet balance Rs." + walletBalance + " is less than Rs." + amount);
        }
        walletBalance -= amount;
    }

    /** Bookkeeping used by the ledger: how much this rider has paid in total. */
    void recordPayment(String method, double amount) {
        if (method.equals("Wallet")) walletPaid += amount; else cashPaid += amount;
    }

    public double getWalletPaid() { return walletPaid; }
    public double getCashPaid()   { return cashPaid; }
    public double getTotalPaid()  { return walletPaid + cashPaid; }

    void addToHistory(Ride ride) { rideHistory.add(ride); }

    /** Read-only view so outsiders cannot change the history (encapsulation). */
    public List<Ride> getRideHistory() { return Collections.unmodifiableList(rideHistory); }
}
