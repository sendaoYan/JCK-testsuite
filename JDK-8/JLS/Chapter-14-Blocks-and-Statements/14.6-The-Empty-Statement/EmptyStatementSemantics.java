/*
 * @test
 * @summary JLS 14.6 (Java SE 8): an empty statement does nothing and always
 *          completes normally if it is reachable; it may serve as the body of
 *          an if or loop statement.
 * @run main EmptyStatementSemantics
 */

public class EmptyStatementSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        int r = 0;
        boolean c = true;
        if (c)
            ;
        else
            r = 1;
        check(r == 0, "empty then-branch completes normally: r=" + r);

        c = false;
        r = 0;
        if (c)
            ;
        else
            r = 1;
        check(r == 1, "empty then-branch skipped when false: r=" + r);

        r = 0;
        { ;; r = 2; }
        check(r == 2, "multiple empty statements complete normally");

        int i = 0;
        while (i++ < 3)
            ;   // empty loop body
        check(i == 4, "empty while body iterates: i=" + i);

        int j = 0;
        for (; j < 5; j++)
            ;
        check(j == 5, "empty for body iterates: j=" + j);

        boolean reached = false;
        done: ;
        reached = true;
        check(reached, "labeled empty statement completes normally");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
