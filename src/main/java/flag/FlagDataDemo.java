package flag;

/**
 * Publishing plain data with a volatile flag.
 *
 * data is not volatile. The writer sets it before writing ready, and the reader
 * reads it after seeing ready == true. Happens-before is transitive:
 *
 *   (1) data = 42     before  (2) ready = true    program order
 *   (2) ready = true  before  (3) read of ready   volatile write, then a read that sees it
 *   (3) read of ready before  (4) read of data    program order
 *
 * So (1) happens-before (4), and the reader always prints 42.
 */
public class FlagDataDemo {

    static int data = 0;
    static volatile boolean ready = false;

    public static void main(String[] args) throws InterruptedException {
        Thread writer = new Thread(() -> {
            data = 42;      // (1)
            ready = true;   // (2)
        });

        Thread reader = new Thread(() -> {
            while (!ready) { // (3) once this reads true
                // spin
            }
            System.out.println("data = " + data); // (4)
        });

        reader.start();
        Thread.sleep(100); // give the reader time to start spinning
        writer.start();

        writer.join();
        reader.join();
    }
}
