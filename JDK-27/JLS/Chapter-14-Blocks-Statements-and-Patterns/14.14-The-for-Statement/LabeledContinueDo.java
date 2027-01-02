/*
 * @test
 * @summary JLS 14.13.1: a continue with label L in a do statement that has
 *          label L evaluates the condition expression before deciding whether
 *          to iterate again.
 * @run main LabeledContinueDo
 */

public class LabeledContinueDo {
    public static void main(String[] args) {
        int count = 0;
        L:
        do {
            count++;
            if (count < 3) continue L;
        } while (count < 3);
        if (count != 3) throw new AssertionError("count == " + count);
        System.out.println("PASS");
    }
}
