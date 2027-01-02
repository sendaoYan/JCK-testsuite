/*
 * @test
 * @summary JLS 14.14.1.3: a continue with label L in an inner for statement
 *          that does not have label L makes the inner for complete abruptly;
 *          the enclosing labeled for then evaluates its ForUpdate and begins a
 *          new iteration.
 * @run main LabeledContinueFor
 */

public class LabeledContinueFor {
    public static void main(String[] args) {
        int innerIterations = 0;
        int outerCount = 0;
        outer:
        for (int i = 0; i < 3; i++) {
            outerCount++;
            inner:
            for (int j = 0; j < 3; j++) {
                innerIterations++;
                continue outer;
            }
        }
        if (outerCount != 3) throw new AssertionError("outerCount == " + outerCount);
        if (innerIterations != 3) throw new AssertionError("innerIterations == " + innerIterations);
        System.out.println("PASS");
    }
}
