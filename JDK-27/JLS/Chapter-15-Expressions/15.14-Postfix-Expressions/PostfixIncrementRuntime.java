/*
 * @test
 * @summary JLS 15.14.2: postfix ++ narrows the result back to the variable
 *          type (byte 127++ wraps to -128), the value of the expression is
 *          the old value (a Byte after boxing), char increments to the next
 *          character, boxed Integer unboxes/boxes, null unboxing throws
 *          NullPointerException, and abrupt completion of the operand leaves
 *          the array component unchanged.
 * @run main PostfixIncrementRuntime
 */

public class PostfixIncrementRuntime {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int boom() {
        throw new IllegalStateException("boom");
    }

    public static void main(String[] args) {
        byte b = 127;
        b++;
        check(b == -128, "byte 127++ wraps to -128");

        byte b2 = -128;
        b2--;
        check(b2 == 127, "byte -128-- wraps to 127");

        byte b3 = 5;
        Object o = b3++;
        check(o instanceof Byte && ((Byte) o).byteValue() == 5 && b3 == 6,
                "postfix expression value is the old value boxed as Byte");

        char c = 'a';
        c++;
        check(c == 'b', "char 'a'++ == 'b'");

        Integer n = 1;
        n++;
        check(n == 2, "Integer unboxes, increments and boxes");

        Integer nil = null;
        boolean npe = false;
        try {
            nil++;
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null Integer++ throws NullPointerException");

        int[] arr = { 5 };
        boolean threw = false;
        try {
            arr[boom()]++;
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw && arr[0] == 5, "abrupt operand leaves array unchanged");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
