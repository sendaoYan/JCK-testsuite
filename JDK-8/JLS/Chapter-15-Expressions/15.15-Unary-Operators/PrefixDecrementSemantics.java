/*
 * @test
 * @summary JLS 15.15.2 (Java SE 8): prefix -- subtracts 1 from the variable,
 *          narrows and/or boxes the difference back to the variable's type if
 *          necessary, and yields the new value; byte/char/Integer variables
 *          obey those store conversions; if the operand evaluation completes
 *          abruptly no decrementation occurs.
 * @run main PrefixDecrementSemantics
 */

public class PrefixDecrementSemantics {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int failIndex() {
        throw new IllegalStateException("index");
    }

    public static void main(String[] args) {
        byte b = -128;
        byte nb = --b;
        check(nb == 127 && b == 127, "--byte -128 wraps to 127 and yields 127");

        char c = 97;
        check(--c == 96 && c == 96, "--char yields and stores '`'");

        Integer I = 1;
        check(--I == 0 && I == 0, "--Integer unboxes, decrements and boxes");

        int i = 5;
        check(--i == 4 && i == 4, "--int yields the new value");

        int[] a = { 1 };
        boolean threw = false;
        try {
            --a[failIndex()];
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw && a[0] == 1,
              "abrupt operand completes abruptly and leaves array component unchanged");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
