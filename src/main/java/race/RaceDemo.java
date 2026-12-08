package race;

/**
 * A data race: two threads increment a shared counter with no synchronization.
 *
 * Run it a few times. The count is usually below 200000, and it changes from
 * run to run.
 */
public class RaceDemo {

    static int count = 0; // one field, shared by both threads

    public static void main(String[] args) throws InterruptedException {
        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                count++; // read, add 1, write
            }
        };

        Thread a = new Thread(increment);
        Thread b = new Thread(increment);
        a.start();
        b.start();
        a.join(); // join gives a happens-before edge from each thread to main,
        b.join(); // so reading count below is not part of the race

        System.out.println("expected 200000, got " + count);
    }
}
