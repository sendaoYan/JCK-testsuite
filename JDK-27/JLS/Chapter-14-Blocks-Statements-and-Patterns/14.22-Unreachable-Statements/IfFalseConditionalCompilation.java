/*
 * @test
 * @summary JLS 14.22: for conditional compilation, the body of if (false) is not
 *          treated as unreachable (unlike while (false)).
 * @run main IfFalseConditionalCompilation
 */

public class IfFalseConditionalCompilation {
    static final boolean DEBUG = false;
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int ran = 0;
        if (DEBUG) { ran++; }   // legal: constant false, but not unreachable
        if (false) { ran++; }   // legal: not unreachable (unlike while (false))
        ran++;                  // both if statements complete normally
        check(ran == 1, "if (false) / if (constant false) bodies not executed; control flows past them");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
