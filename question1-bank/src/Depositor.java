/** Depositor created by EXTENDING Thread. */
public class Depositor extends Thread {
    private final BankAccount account;

    public Depositor(BankAccount account) {
        super("Depositor");
        this.account = account;
    }

    @Override
    public void run() {
        double[] amounts = {30_000, 20_000, 50_000, 25_000, 40_000};
        for (double a : amounts) {
            account.deposit(a);
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                System.out.println("Depositor interrupted.");
                return;
            }
        }
    }
}
