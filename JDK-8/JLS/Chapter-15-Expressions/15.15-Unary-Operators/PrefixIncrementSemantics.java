/*
 * @test
 * @summary JLS 15.15.1 (Java SE 8): prefix ++ adds 1 to the variable, narrows
 *          and/or boxes the sum back to the variable's type if necessary, and
 *          yields the new value; byte/char/Integer variables obey those store
 *          conversions; if the operand evaluation completes abruptly no
 *          incrementation occurs.
 * @run main PrefixIncrementSemantics
 */

public class PrefixIncrementSemantics {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int failIndex() {
        throw new IllegalStateException("index");
    }

    public static void main(String[] args) {
        byte b = 127;
        byte nb = ++b;
        check(nb == -128 && b == -128, "++byte 127 wraps to -128 and yields -128");

        char c = 97;
        check(++c == 98 && c == 98, "++char yields and stores 'b'");

        Integer I = 1;
        check(++I == 2 && I == 2, "++Integer unboxes, increments and boxes");

        int i = 5;
        check(++i == 6 && i == 6, "++int yields the new value");

        int[] a = { 1 };
        boolean threw = false;
        try {
            ++a[failIndex()];
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw && a[0] == 1,
              "abrupt operand completes abruptly and leaves array component unchanged");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
