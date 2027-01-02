/*
 * @test
 * @summary JLS 16.1.6: a switch rule that introduces a throw statement
 *          satisfies the definite-assignment rule for a switch expression, so
 *          the other rules need not assign the variable on that path.
 * @run main SwitchExpressionThrowArmDA
 */

public class SwitchExpressionThrowArmDA {
    static int pick(int k) {
        int x;
        int r = switch (k) {
            case 1 -> throw new IllegalArgumentException();
            default -> { x = 5; yield 2; }
        };
        return x + r;
    }

    public static void main(String[] args) {
        if (pick(2) != 7) throw new AssertionError("pick(2)");
        boolean threw = false;
        try {
            pick(1);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        if (!threw) throw new AssertionError("pick(1) must throw");
        System.out.println("PASS");
    }
}
