/*
 * @test
 * @summary JLS 19 (SwitchBlock): the block form of a switch statement may end
 *          with one or more switch labels that have no statements after them;
 *          control falls out of the switch when such a trailing label matches.
 * @run main SwitchTrailingBareLabel
 */

public class SwitchTrailingBareLabel {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int trailingDefault(int k) {
        int x = 0;
        switch (k) {
            case 0: x = 1; break;
            default:
        }
        return x;
    }

    static int trailingLabels(int k) {
        int x = 0;
        switch (k) {
            case 0: x = 1; break;
            case 1:
            default:
        }
        return x;
    }

    public static void main(String[] args) {
        check(trailingDefault(0) == 1, "case group assigns and breaks");
        check(trailingDefault(5) == 0, "trailing bare default falls out");
        check(trailingLabels(0) == 1, "case 0 group runs");
        check(trailingLabels(1) == 0 && trailingLabels(9) == 0,
              "trailing bare case/default labels fall out");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
