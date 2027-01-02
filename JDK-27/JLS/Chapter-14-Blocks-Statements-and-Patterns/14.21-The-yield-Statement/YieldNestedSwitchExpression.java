/*
 * @test
 * @summary JLS 14.21: a yield statement transfers control to the innermost
 *          enclosing switch expression.
 * @run main YieldNestedSwitchExpression
 */

public class YieldNestedSwitchExpression {
    static int outer(int a, int b) {
        return switch (a) {
            default -> {
                int r = switch (b) {
                    default -> { yield 2; }
                };
                yield r;
            }
        };
    }

    public static void main(String[] args) {
        if (outer(1, 2) != 2) throw new AssertionError("outer == " + outer(1, 2));
        System.out.println("PASS");
    }
}
