/*
 * @test
 * @summary JLS 16.2.9 (Java SE 8): after a switch statement V is definitely
 *          assigned when there is a default label, no switch label is
 *          immediately before the closing brace, V is definitely assigned
 *          after the last block-statement of the last group, and V is
 *          definitely assigned before every break that may exit the switch.
 * @run main SwitchDefiniteAssignmentDA
 */

public class SwitchDefiniteAssignmentDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(int k) {
        int x;
        switch (k) {
            case 0: x = 1; break;
            default: x = 2;
        }
        return x;
    }

    public static void main(String[] args) {
        check(run(0) == 1, "case 0 assigns x before break");
        check(run(5) == 2, "default assigns x and falls out of the switch");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
