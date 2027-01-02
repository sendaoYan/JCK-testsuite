/*
 * @test
 * @summary JLS 15.14.2 (Java SE 8): postfix ++ adds 1 to the variable, narrows
 *          and/or boxes the sum back to the variable's type if necessary, and
 *          yields the previous value; byte/char/Integer variables obey those
 *          store conversions; if the operand evaluation completes abruptly no
 *          increment occurs.
 * @run main PostfixIncrementSemantics
 */

public class PostfixIncrementSemantics {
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
        int oldByte = b++;
        check(oldByte == 127 && b == -128, "byte 127++ yields 127 and wraps to -128");

        char c = 97;
        char oldChar = c++;
        check(oldChar == 97 && c == 98, "char 'a'++ yields 'a' and stores 'b'");

        Integer I = 127;
        Object oldI = I++;
        check(oldI instanceof Integer && ((Integer) oldI) == 127 && I == 128,
              "Integer 127++ yields old boxed 127 and stores 128");

        int i = 5;
        int oldInt = i++;
        check(oldInt == 5 && i == 6, "int postfix yields the value before incrementation");

        int[] a = { 1 };
        boolean threw = false;
        try {
            a[failIndex()]++;
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw && a[0] == 1,
              "abrupt operand completes abruptly and leaves array component unchanged");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
