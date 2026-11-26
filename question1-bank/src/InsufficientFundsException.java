/** User-defined checked exception thrown when a withdrawal request is not allowed. */
public class InsufficientFundsException extends Exception {
    private final double amount;

    public InsufficientFundsException(String message, double amount) {
        super(message);
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }
}
