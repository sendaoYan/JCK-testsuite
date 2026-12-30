/*
 * @test
 * @summary JLS 15.25: the conditional operator ? : evaluates only the chosen
 *          operand; its type is determined by numeric promotion or the common
 *          reference supertype of the operands.
 * @run main ConditionalOperator
 */

public class ConditionalOperator {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int side = 0;
    // A non-constant condition keeps javac from folding the whole expression.
    static boolean flag() { return true; }
    static int val(int v, int tag) { side = tag; return v; }

    public static void main(String[] args) {
        side = 0;
        int c = flag() ? val(1, 1) : val(2, 2);
        check(c == 1 && side == 1, "only then-branch evaluated");

        side = 0;
        int d = (!flag()) ? val(1, 3) : val(2, 4);
        check(d == 2 && side == 4, "only else-branch evaluated");

        double e = flag() ? 1 : 2.5;                 // numeric promotion to double
        check(e == 1.0, "numeric promotion to double");

        Object o = flag() ? "s" : Integer.valueOf(1);   // lub -> Object
        check(o instanceof String, "reference conditional lub");

        Integer i = (!flag()) ? Integer.valueOf(1) : null;
        check(i == null, "null reference conditional");

        boolean b = flag() ? true : false;
        check(b, "boolean conditional");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
