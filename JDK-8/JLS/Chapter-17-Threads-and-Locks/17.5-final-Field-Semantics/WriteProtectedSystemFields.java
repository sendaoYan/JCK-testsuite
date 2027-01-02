/*
 * @test
 * @summary JLS 17.5.4 (Java SE 8): System.in, System.out and System.err are
 *          write-protected final fields that may be changed by setIn,
 *          setOut and setErr; unlike ordinary final fields, their reads are
 *          affected by synchronization events.
 * @run main WriteProtectedSystemFields
 */

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class WriteProtectedSystemFields {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static volatile int dummy;

    public static void main(String[] args) throws Exception {
        PrintStream orig = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true);
        try {
            System.setOut(ps);
            System.out.println("x");
            synchronized (WriteProtectedSystemFields.class) { }
            dummy = dummy + 1;   // volatile read/write
            check(System.out == ps, "System.out still refers to new stream after synchronization");
            check(baos.toString().contains("x"), "output went to the replaced stream");
        } finally {
            System.setOut(orig);
        }
        check(System.out == orig, "System.out restored");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
