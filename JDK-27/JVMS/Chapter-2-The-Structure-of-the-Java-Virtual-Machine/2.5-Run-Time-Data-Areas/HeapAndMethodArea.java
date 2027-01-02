/*
 * @test
 * @summary JVMS 2.5.3/2.5.4: the heap and the method area are shared among all
 *          threads.  An object or array allocated by one thread is the same
 *          reference when read by another thread, and per-class data such as a
 *          static field is shared across threads.
 * @run main HeapAndMethodArea
 */

public class HeapAndMethodArea {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Box {
        static int shared = 0;
        int value;
        Box(int v) { value = v; }
    }

    static volatile Box publishedBox;
    static volatile int[] publishedArray;
    static volatile Object publishedObject;
    static final Box[] createdBox = new Box[1];
    static final int[][] createdArray = new int[1][];
    static final Object[] createdObject = new Object[1];
    static volatile int sharedSeenByReader = -1;

    public static void main(String[] args) throws Exception {
        // Thread A allocates objects and arrays on the heap and publishes them.
        Thread writer = new Thread(() -> {
            Box b = new Box(7);
            createdBox[0] = b;
            publishedBox = b;

            int[] a = {1, 2, 3};
            createdArray[0] = a;
            publishedArray = a;

            Object o = new Object();
            createdObject[0] = o;
            publishedObject = o;

            Box.shared = 99;
        });
        writer.start();
        writer.join();

        // Thread B reads the published references; the heap is shared among
        // all threads, so they denote the exact same objects.
        final Box[] seenBox = new Box[1];
        final int[][] seenArray = new int[1][];
        final Object[] seenObject = new Object[1];
        Thread reader = new Thread(() -> {
            seenBox[0] = publishedBox;
            seenArray[0] = publishedArray;
            seenObject[0] = publishedObject;
            sharedSeenByReader = Box.shared;
            Box.shared = 123;
        });
        reader.start();
        reader.join();

        check(seenBox[0] == createdBox[0],
                "object allocated in one thread is the same reference in another thread");
        check(seenBox[0].value == 7,
                "field value written before publication is visible to the reader thread");
        check(seenArray[0] == createdArray[0] && seenArray[0].length == 3
                && seenArray[0][2] == 3,
                "array allocated in one thread is the same reference in another thread");
        check(seenObject[0] == createdObject[0],
                "plain object identity is shared across threads");

        // The method area holds per-class data shared among all threads.
        check(sharedSeenByReader == 99,
                "static field written by writer thread is visible to reader thread");
        check(Box.shared == 123,
                "static field written by reader thread is visible to main thread");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
