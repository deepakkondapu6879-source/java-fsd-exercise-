/** Anything a rider can pay with (interface + polymorphism). */
public interface PaymentMethod {
    void pay(Rider rider, double amount) throws InsufficientBalanceException;

    String getName();
}
