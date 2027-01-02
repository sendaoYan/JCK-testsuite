/*
 * @test
 * @summary JLS 14.14.1.2: if the Expression of a basic for statement has type
 *          Boolean, it is subjected to unboxing conversion on each evaluation.
 * @run main ForConditionBooleanUnboxing
 */

public class ForConditionBooleanUnboxing {
    public static void main(String[] args) {
        Boolean b = Boolean.TRUE;
        int n = 0;
        for (; b; ) {
            n++;
            b = Boolean.FALSE;
        }
        if (n != 1) throw new AssertionError("n == " + n);
        System.out.println("PASS");
    }
}
