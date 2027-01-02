/*
 * @test
 * @summary JLS 14.12.1: when an inner while statement does not have label L and
 *          its body completes abruptly with continue L, the inner while
 *          completes abruptly with continue L; an enclosing labeled while then
 *          begins a new iteration.
 * @run main WhileContinueLabelToOuter
 */

public class WhileContinueLabelToOuter {
    public static void main(String[] args) {
        int i = 0;
        int innerIterations = 0;
        outer:
        while (i < 3) {
            while (true) {
                innerIterations++;
                i++;
                continue outer;
            }
        }
        if (i != 3) throw new AssertionError("i == " + i);
        if (innerIterations != 3) throw new AssertionError("innerIterations == " + innerIterations);
        System.out.println("PASS");
    }
}
