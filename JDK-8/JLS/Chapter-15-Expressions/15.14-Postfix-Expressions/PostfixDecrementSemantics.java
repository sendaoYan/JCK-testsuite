/*
 * @test
 * @summary JLS 15.14.3 (Java SE 8): postfix -- subtracts 1 from the variable,
 *          narrows and/or boxes the difference back to the variable's type if
 *          necessary, and yields the previous value; byte/char/Integer
 *          variables obey those store conversions; if the operand evaluation
 *          completes abruptly no decrement occurs.
 * @run main PostfixDecrementSemantics
 */

public class PostfixDecrementSemantics {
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
        int oldByte = b--;
        check(oldByte == -128 && b == 127, "byte -128-- yields -128 and wraps to 127");

        char c = 97;
        char oldChar = c--;
        check(oldChar == 97 && c == 96, "char 'a'-- yields 'a' and stores '`'");

        Integer I = -128;
        Object oldI = I--;
        check(oldI instanceof Integer && ((Integer) oldI) == -128 && I == -129,
              "Integer -128-- yields old boxed -128 and stores -129");

        int i = 5;
        int oldInt = i--;
        check(oldInt == 5 && i == 4, "int postfix -- yields the value before decrementation");

        int[] a = { 1 };
        boolean threw = false;
        try {
            a[failIndex()]--;
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw && a[0] == 1,
              "abrupt operand completes abruptly and leaves array component unchanged");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
