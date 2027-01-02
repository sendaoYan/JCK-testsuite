/*
 * @test
 * @summary JLS 16.2.8 (Java SE 8): in "assert e1 : e2", the definite
 *          assignment state before e2 is the state after e1 when false, so a
 *          variable assigned earlier in e2 is definitely assigned for a later
 *          read inside e2.  (The assert statement still does not make it
 *          definitely assigned after the assert, so a read after the assert
 *          would be an error.)
 * @run main/othervm -ea AssertDetailOrderingDA
 */

public class AssertDetailOrderingDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void run(boolean b) {
        int x;
        assert b : ((x = 1) + x);
    }

    public static void main(String[] args) {
        boolean ok = true;
        try {
            run(true);
        } catch (AssertionError e) {
            ok = false;
        }
        check(ok, "assert true does not throw");

        boolean threw = false;
        try {
            run(false);
        } catch (AssertionError e) {
            threw = true;
            check("2".equals(e.getMessage()), "detail expression evaluated: " + e.getMessage());
        }
        check(threw, "assert false throws AssertionError when assertions are enabled");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
