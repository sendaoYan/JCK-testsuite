/*
 * @test
 * @summary JLS 3.10.2: a program can represent infinities without producing a
 *          compile-time error by using constant expressions such as 1f/0f or
 *          -1d/0d.
 * @run main FloatingPointInfinityConstantExpression
 */
public class FloatingPointInfinityConstantExpression {
    static final float POS_F = 1f / 0f;
    static final double NEG_D = -1d / 0d;

    public static void main(String[] args) {
        float f = 1f / 0f;
        double d = -1d / 0d;
        if (f != Float.POSITIVE_INFINITY) {
            throw new AssertionError("1f/0f != POSITIVE_INFINITY");
        }
        if (d != Double.NEGATIVE_INFINITY) {
            throw new AssertionError("-1d/0d != NEGATIVE_INFINITY");
        }
        if (POS_F != Float.POSITIVE_INFINITY) {
            throw new AssertionError("constant 1f/0f != POSITIVE_INFINITY");
        }
        if (NEG_D != Double.NEGATIVE_INFINITY) {
            throw new AssertionError("constant -1d/0d != NEGATIVE_INFINITY");
        }
        System.out.println("PASS");
    }
}
