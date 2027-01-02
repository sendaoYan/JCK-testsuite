/*
 * @test
 * @summary JLS 14.12.1: a continue with label L inside a for statement nested
 *          in a labeled while causes the for to complete abruptly; the labeled
 *          while then re-evaluates its condition.
 * @run main LabeledContinueWhile
 */

public class LabeledContinueWhile {
    public static void main(String[] args) {
        int i = 0;
        int inner = 0;
        L:
        while (i < 3) {
            for (;;) {
                inner++;
                i++;
                continue L;
            }
        }
        if (i != 3) throw new AssertionError("i == " + i);
        if (inner != 3) throw new AssertionError("inner == " + inner);
        System.out.println("PASS");
    }
}
