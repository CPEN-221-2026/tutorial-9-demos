package flag;

/**
 * A volatile flag on its own.
 *
 * The reader spins until main sets done. Since done is volatile, the reader
 * sees the write and stops.
 *
 * Try removing volatile: the reader is then allowed to keep using an old value
 * of done, and it may spin forever.
 */
public class FlagDemo {

    static volatile boolean done = false;

    public static void main(String[] args) throws InterruptedException {
        Thread reader = new Thread(() -> {
            while (!done) {
                // spin
            }
            System.out.println("reader saw done");
        });
        reader.start();

        Thread.sleep(100); // give the reader time to start spinning
        done = true;

        reader.join();
    }
}
