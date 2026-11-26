/** Withdrawer created by IMPLEMENTING Runnable. */
public class Withdrawer implements Runnable {
    private final BankAccount account;

    public Withdrawer(BankAccount account) {
        this.account = account;
    }

    @Override
    public void run() {
        double[] amounts = {40_000, 15_000, 60_000, 20_000, 30_000};
        for (double a : amounts) {
            try {
                account.withdraw(a);
                Thread.sleep(300);
            } catch (InsufficientFundsException e) {
                System.out.println("Withdrawal refused: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("Withdrawer interrupted.");
                return;
            }
        }
    }
}
