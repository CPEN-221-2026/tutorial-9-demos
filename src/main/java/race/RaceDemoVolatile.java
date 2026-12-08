package race;

/**
 * RaceDemo with one change: count is volatile.
 *
 * There is no longer a data race on count. Every read sees the last write
 * before it in the synchronization order. The count can still come out below
 * 200000, though, because count++ is still three separate steps and the
 * threads can interleave between them.
 */
public class RaceDemoVolatile {

    static volatile int count = 0;

    public static void main(String[] args) throws InterruptedException {
        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                count++; // volatile orders each read and write, but doesn't make the three steps atomic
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
