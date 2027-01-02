/*
 * @test
 * @summary JLS 17.7 (Java SE 8): writes to and reads of references are
 *          always atomic, regardless of whether they are implemented as
 *          32-bit or 64-bit values; a reader of a non-volatile reference
 *          never observes null or a partially constructed reference.
 * @run main ReferenceAtomicity
 */

public class ReferenceAtomicity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object ref = new int[] { 1, 2, 3 };
    static volatile boolean readerStarted;
    static volatile boolean stop;
    static volatile boolean failed;
    static volatile int reads;
    static final int ITERS = 1_000_000;

    public static void main(String[] args) throws Exception {
        Thread writer = new Thread(() -> {
            while (!readerStarted) Thread.yield();
            int[] a = { 1, 2, 3 };
            int[] b = { 4, 5, 6 };
            for (int i = 0; i < ITERS; i++) {
                ref = ((i & 1) == 0) ? a : b;
            }
            stop = true;
        });
        Thread reader = new Thread(() -> {
            readerStarted = true;
            do {
                Object o = ref;
                reads++;
                if (o == null) {
                    failed = true;
                    return;
                }
                int[] arr = (int[]) o;
                if (arr.length != 3
                        || (arr[0] != 1 && arr[0] != 4)
                        || arr[2] != arr[0] + 2) {
                    failed = true;
                    return;
                }
            } while (!stop);
        });
        reader.start();
        writer.start();
        writer.join(10000);
        reader.join(10000);
        check(!writer.isAlive() && !reader.isAlive(), "threads terminated");
        check(!failed, "reference reads and writes were always atomic");
        check(reads > 0, "reader observed the reference " + reads + " times");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
