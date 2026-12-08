package race;

/**
 * RaceDemo with count++ inside a synchronized block.
 *
 * Only one thread can be inside the block at a time, so the three steps of
 * count++ can't interleave (no bad interleaving). Leaving the block
 * happens-before the next entry on the same lock, so each increment sees the
 * previous one (no data race).
 *
 * The count is always 200000.
 */
public class RaceDemoSynchronized {

    static int count = 0; // plain field; the lock does the synchronizing
    static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {
        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                synchronized (lock) {
                    count++;
                }
            }
        };

        Thread a = new Thread(increment);
        Thread b = new Thread(increment);
        a.start();
        b.start();
        a.join();
        b.join();

        System.out.println("expected 200000, got " + count);
    }
}
