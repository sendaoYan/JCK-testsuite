/*
 * @test
 * @summary JLS 17.5.4: System.in, System.out and System.err are write-protected
 *          static final fields that can be changed only by System.setIn,
 *          System.setOut and System.setErr; the setters change the value
 *          observed through the field and the new streams are used.
 * @run main/othervm SystemWriteProtectedFields
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

public class SystemWriteProtectedFields {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        InputStream oldIn = System.in;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(bos, true, "UTF-8");
            System.setOut(ps);
            check(System.out == ps, "System.setOut changes System.out");
            System.out.println("hello-out");
            check(bos.toString("UTF-8").contains("hello-out"), "writes go to the new System.out");

            ByteArrayOutputStream ebs = new ByteArrayOutputStream();
            PrintStream eps = new PrintStream(ebs, true, "UTF-8");
            System.setErr(eps);
            check(System.err == eps, "System.setErr changes System.err");
            System.err.println("hello-err");
            check(ebs.toString("UTF-8").contains("hello-err"), "writes go to the new System.err");

            byte[] bytes = { 1, 2, 3 };
            InputStream ins = new ByteArrayInputStream(bytes);
            System.setIn(ins);
            check(System.in == ins, "System.setIn changes System.in");
            check(System.in.read() == 1, "System.in reads from the new stream");
        } finally {
            System.setOut(oldOut);
            System.setErr(oldErr);
            System.setIn(oldIn);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
