/*
 * @test
 * @summary JLS 14.11.3: if no statements follow the switch label that applies,
 *          the switch statement completes normally.
 * @run main SwitchEmptyLabelCompletesNormally
 */

public class SwitchEmptyLabelCompletesNormally {
    public static void main(String[] args) {
        int after = 0;
        switch (1) {
            case 1:
        }
        after++;
        if (after != 1) throw new AssertionError("after == " + after);

        int n = 0;
        switch (2) {
            case 2 -> { }
            default -> { }
        }
        n++;
        if (n != 1) throw new AssertionError("rule block: " + n);

        int m = 0;
        switch (3) {
            case 3 -> { break; }
            default -> { }
        }
        m++;
        if (m != 1) throw new AssertionError("rule break: " + m);
        System.out.println("PASS");
    }
}
