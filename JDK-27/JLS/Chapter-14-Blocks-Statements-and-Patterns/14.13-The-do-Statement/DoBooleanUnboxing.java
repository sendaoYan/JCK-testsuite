/*
 * @test
 * @summary JLS 14.13: the expression of a do statement may have type Boolean
 *          and is subjected to unboxing conversion on each evaluation.
 * @run main DoBooleanUnboxing
 */

public class DoBooleanUnboxing {
    public static void main(String[] args) {
        Boolean b = Boolean.TRUE;
        int n = 0;
        do {
            n++;
            b = n < 3;
        } while (b);
        if (n != 3) throw new AssertionError("n == " + n);
        System.out.println("PASS");
    }
}
