/** Bank account shared by two threads. All state changes are synchronized. */
public class BankAccount {
    /** Largest single withdrawal the bank will ever allow (MWK). */
    public static final double WITHDRAWAL_LIMIT = 500_000;

    private final String holder;
    private double balance;

    public BankAccount(String holder, double openingBalance) {
        this.holder = holder;
        this.balance = openingBalance;
    }

    public synchronized void deposit(double amount) {
        balance += amount;
        System.out.printf("[%s] DEPOSIT  MWK %,.2f -> balance MWK %,.2f%n",
                Thread.currentThread().getName(), amount, balance);
        notifyAll(); // wake up a withdrawer that is waiting for funds
    }

    public synchronized void withdraw(double amount)
            throws InsufficientFundsException, InterruptedException {
        if (amount > WITHDRAWAL_LIMIT) {
            throw new InsufficientFundsException(
                    "Withdrawal of MWK " + amount + " exceeds the limit of MWK " + WITHDRAWAL_LIMIT,
                    amount);
        }
        while (balance < amount) {            // loop guards against spurious wake-ups
            System.out.printf("[%s] balance MWK %,.2f too low for MWK %,.2f - waiting...%n",
                    Thread.currentThread().getName(), balance, amount);
            wait();                           // releases the lock until depositor notifies
        }
        balance -= amount;
        System.out.printf("[%s] WITHDRAW MWK %,.2f -> balance MWK %,.2f%n",
                Thread.currentThread().getName(), amount, balance);
    }

    public synchronized double getBalance() {
        return balance;
    }

    public String getHolder() {
        return holder;
    }
}
