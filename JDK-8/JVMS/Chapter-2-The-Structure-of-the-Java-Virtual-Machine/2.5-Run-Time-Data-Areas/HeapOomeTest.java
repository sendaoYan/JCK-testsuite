/*
 * @test
 * @summary JVMS 2.5.3: the heap is the run-time data area from which memory
 *          for all class instances and arrays is allocated; if a computation
 *          requires more heap than can be made available, the Java Virtual
 *          Machine throws an OutOfMemoryError.  The error is catchable and
 *          the VM remains usable after unreachable objects are released.
 * @run main/othervm -Xmx16m HeapOomeTest
 */

import java.util.ArrayList;
import java.util.List;

public class HeapOomeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(Runtime.getRuntime().maxMemory() <= 64L * 1024 * 1024,
                "heap is bounded by -Xmx16m");

        List<byte[]> hold = new ArrayList<byte[]>();
        boolean oome = false;
        int allocated = 0;
        try {
            for (int i = 0; i < 10000; i++) {
                hold.add(new byte[1 << 20]);
                allocated++;
            }
        } catch (OutOfMemoryError expected) {
            oome = true;
        }
        check(oome, "heap exhaustion throws OutOfMemoryError");
        check(allocated > 0, "some heap blocks were allocated before exhaustion");

        // Release the held blocks; the VM must still be able to allocate.
        hold.clear();
        byte[] after = null;
        for (int attempt = 0; attempt < 5 && after == null; attempt++) {
            try {
                after = new byte[1 << 20];
            } catch (OutOfMemoryError retry) {
                System.gc();
            }
        }
        check(after != null && after.length == (1 << 20),
                "heap allocation works again after OutOfMemoryError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
