package bank;

/**
 * A bad interleaving with no data race.
 *
 * Every access to balance goes through a synchronized method, so there is no
 * data race. The bug is that each customer checks the balance and withdraws in
 * two separate calls, and the other customer can run in between.
 *
 * Spec: the balance never goes below 0.
 *
 * The sleep between the check and the withdraw stands in for real work
 * (logging, a database call, ...). It widens the window so the bug shows up on
 * almost every run.
 */
public class BankAccountDemo {

    static class BankAccount {
        private int balance;

        BankAccount(int balance) {
            this.balance = balance;
        }

        // Each method is atomic on its own...
        synchronized int getBalance() {
            return balance;
        }

        synchronized void withdraw(int amount) {
            balance -= amount;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount(100);

        Runnable customer = () -> {
            // ...but check-then-act across two calls is not.
            if (account.getBalance() >= 100) {
                try {
                    Thread.sleep(10); // the other customer can run here
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                account.withdraw(100); // the check may no longer hold
            }
        };

        Thread a = new Thread(customer);
        Thread b = new Thread(customer);
        a.start();
        b.start();
        a.join();
        b.join();

        System.out.println("balance = " + account.getBalance() + " (spec: never below 0)");
    }
}
