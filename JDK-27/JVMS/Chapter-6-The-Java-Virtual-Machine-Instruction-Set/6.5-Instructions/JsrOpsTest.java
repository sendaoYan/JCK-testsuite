/*
 * @test
 * @summary JVMS 6.5: jsr/jsr_w push the address of the following instruction
 *          as a returnAddress and ret returns to that address, so execution
 *          continues after the call.  A version 50.0 class carrying a
 *          StackMapTable exercises the type-checking verifier's jsr/ret
 *          handling (jsr/jsr_w/ret are forbidden in class files of version
 *          51.0 or above; see JsrSubroutineOpsTest for the version 71
 *          negative and the aload-of-returnAddress negative).
 * @compile JsrOps.jasm
 * @run main JsrOpsTest
 */

public class JsrOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(JsrOps.jsr() == 7, "jsr round-trip");
        check(JsrOps.jsrW() == 9, "jsr_w round-trip");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
