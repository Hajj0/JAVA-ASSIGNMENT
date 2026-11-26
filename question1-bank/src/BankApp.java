import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Program 1 - main class: keyboard input, exceptions, threads, join(). */
public class BankApp {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        String name = "Unknown";
        double opening = 0;

        try {
            System.out.print("Enter account holder's name: ");
            name = in.nextLine().trim();

            while (true) {
                try {
                    System.out.print("Enter opening balance (MWK): ");
                    opening = in.nextDouble();
                    if (opening < 0) {
                        System.out.println("Balance cannot be negative. Try again.");
                        continue;
                    }
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input: please type a number, e.g. 25000.50");
                    in.next(); // discard the bad token
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("No input available. Using defaults.");
        } finally {
            System.out.println("--- Input stage finished ---");
        }

        BankAccount account = new BankAccount(name, opening);
        System.out.printf("%nAccount holder: %s | Opening balance: MWK %,.2f%n%n",
                account.getHolder(), account.getBalance());

        // Demonstrate the user-defined checked exception directly
        try {
            account.withdraw(600_000);
        } catch (InsufficientFundsException e) {
            System.out.println("Caught: " + e.getMessage() + "\n");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Thread depositor = new Depositor(account);                    // extends Thread
        Thread withdrawer = new Thread(new Withdrawer(account), "Withdrawer"); // Runnable
        depositor.setPriority(Thread.MAX_PRIORITY);
        withdrawer.setPriority(Thread.NORM_PRIORITY);

        depositor.start();
        withdrawer.start();

        try {
            depositor.join();   // main waits for both threads
            withdrawer.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted.");
        }

        System.out.printf("%nFINAL BALANCE for %s: MWK %,.2f%n", name, account.getBalance());
        System.out.println("Thank you for banking with us.");
    }
}
