package race;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * RaceDemo with count++ guarded by an explicit Lock.
 *
 * Only one thread can hold the lock at a time, so the three steps of count++
 * can't interleave (no bad interleaving). Each unlock() happens-before the next
 * lock() of the same lock, so each increment sees the previous one (no data race).
 *
 * The count is always 200000.
 */
public class RaceDemoLock {

    static int count = 0; // plain field; the lock does the synchronizing
    static final Lock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                lock.lock();
                try {
                    count++;
                } finally {
                    lock.unlock(); // in finally so the lock is always released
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
