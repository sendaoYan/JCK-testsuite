/*
 * @test
 * @summary JLS 16.2.12 (Java SE 8): after a for statement V is definitely
 *          assigned if no condition is present (or it is definitely assigned
 *          after the condition when false) and V is definitely assigned
 *          before every break targeting the for; before the contained
 *          statement V is assigned after the initialization part when no
 *          condition is present.  The initialization part is evaluated left
 *          to right (16.2.12.1).
 * @run main ForStatementDA
 */

public class ForStatementDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int forever() {
        int x;
        for (;;) {
            x = 1;
            break;
        }
        return x;
    }

    static int initList() {
        int a, b;
        for (a = 1, b = a; ; ) {
            break;
        }
        return b;
    }

    static int blankFinalForever() {
        final int k;
        for (;;) {
            k = 1;
            break;
        }
        return k;
    }

    public static void main(String[] args) {
        check(forever() == 1, "for(;;) assigns x before break and x is assigned after");
        check(initList() == 1, "for initialization list assigns a before b = a");
        check(blankFinalForever() == 1, "blank final assigned once in for(;;) body");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
