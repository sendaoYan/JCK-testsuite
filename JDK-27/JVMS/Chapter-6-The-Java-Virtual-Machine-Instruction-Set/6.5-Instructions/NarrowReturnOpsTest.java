/*
 * @test
 * @summary JVMS 6.5: ireturn narrows to the method's declared return type:
 *          ()B returning 300 yields 44, ()C returning 0x10041 yields 'A',
 *          ()S returning 0x10002 yields 2, and ()Z returning 7 yields true.
 * @compile NarrowReturnOps.jasm
 * @run main NarrowReturnOpsTest
 */

public class NarrowReturnOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(NarrowReturnOps.retByte() == (byte) 300, "ireturn ()B narrows 300 to 44");
        check(NarrowReturnOps.retByte() == 44, "ireturn ()B returns 44");
        check(NarrowReturnOps.retChar() == (char) 0x10041, "ireturn ()C narrows to low 16 bits");
        check(NarrowReturnOps.retChar() == 'A', "ireturn ()C returns 'A'");
        check(NarrowReturnOps.retShort() == (short) 0x10002, "ireturn ()S narrows to 2");
        check(NarrowReturnOps.retBoolean(), "ireturn ()Z narrows 7 to true");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
