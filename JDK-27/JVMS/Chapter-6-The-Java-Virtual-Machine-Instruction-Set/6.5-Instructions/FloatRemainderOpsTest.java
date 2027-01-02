/*
 * @test
 * @summary JVMS 6.5: drem/frem remainder matrix.  The result uses a truncating
 *          quotient (result = value1 - value2*q), so 7.5 drem 2.0 is 1.5 and
 *          not the IEEE remainder -0.5; NaN operands, an infinite dividend or
 *          a zero divisor give NaN, a zero dividend or a finite dividend with
 *          an infinite divisor returns the dividend, and the sign follows the
 *          dividend.  Neither instruction throws.
 * @compile FloatRemainderOps.jasm
 * @run main FloatRemainderOpsTest
 */

public class FloatRemainderOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double d(double v) { return v; }
    static float f(float v) { return v; }

    public static void main(String[] args) {
        // Truncating remainder, distinct from Math.IEEEremainder.
        check(FloatRemainderOps.drem(7.5, 2.0) == 1.5, "drem 7.5 % 2.0 == 1.5");
        check(Math.IEEEremainder(7.5, 2.0) == -0.5,
              "Math.IEEEremainder(7.5, 2.0) is -0.5 (contrast with drem)");
        check(FloatRemainderOps.drem(-7.5, 2.0) == -1.5, "drem sign follows dividend");
        check(FloatRemainderOps.drem(5.5, -2.0) == 1.5, "drem divisor sign ignored");

        // NaN on either side, infinite dividend, zero divisor -> NaN.
        check(Double.isNaN(FloatRemainderOps.drem(Double.NaN, 2.0)), "drem NaN dividend");
        check(Double.isNaN(FloatRemainderOps.drem(2.0, Double.NaN)), "drem NaN divisor");
        check(Double.isNaN(FloatRemainderOps.drem(Double.POSITIVE_INFINITY, 2.0)),
              "drem +inf dividend");
        check(Double.isNaN(FloatRemainderOps.drem(Double.NEGATIVE_INFINITY, 2.0)),
              "drem -inf dividend");
        check(Double.isNaN(FloatRemainderOps.drem(5.0, 0.0)), "drem zero divisor");
        check(Double.isNaN(FloatRemainderOps.drem(-5.0, -0.0)), "drem -0.0 divisor");

        // Finite dividend with infinite divisor returns the dividend.
        check(FloatRemainderOps.drem(5.0, Double.POSITIVE_INFINITY) == 5.0,
              "drem finite % +inf == dividend");
        check(FloatRemainderOps.drem(-5.0, Double.NEGATIVE_INFINITY) == -5.0,
              "drem -finite % -inf == dividend");

        // Zero dividend returns the dividend, preserving its sign.
        check(Double.doubleToRawLongBits(FloatRemainderOps.drem(0.0, 2.0))
              == Double.doubleToRawLongBits(0.0), "drem +0.0 % 2.0 is +0.0");
        check(Double.doubleToRawLongBits(FloatRemainderOps.drem(-0.0, 2.0))
              == Double.doubleToRawLongBits(-0.0), "drem -0.0 % 2.0 is -0.0");

        // Double.MIN_VALUE % -1.0 equals the dividend (sign of dividend).
        check(FloatRemainderOps.drem(Double.MIN_VALUE, -1.0) == Double.MIN_VALUE,
              "drem MIN_VALUE % -1 == MIN_VALUE");
        check(FloatRemainderOps.drem(-Double.MIN_VALUE, -1.0) == -Double.MIN_VALUE,
              "drem -MIN_VALUE % -1 == -MIN_VALUE");

        // frem matrix.
        check(FloatRemainderOps.frem(7.5f, 2.0f) == 1.5f, "frem 7.5f % 2.0f == 1.5f");
        check(FloatRemainderOps.frem(-7.5f, 2.0f) == -1.5f, "frem sign follows dividend");
        check(FloatRemainderOps.frem(5.5f, -2.0f) == 1.5f, "frem divisor sign ignored");
        check(Float.isNaN(FloatRemainderOps.frem(Float.NaN, 2.0f)), "frem NaN dividend");
        check(Float.isNaN(FloatRemainderOps.frem(2.0f, Float.NaN)), "frem NaN divisor");
        check(Float.isNaN(FloatRemainderOps.frem(Float.POSITIVE_INFINITY, 2.0f)),
              "frem inf dividend");
        check(Float.isNaN(FloatRemainderOps.frem(2.0f, 0.0f)), "frem zero divisor");
        check(FloatRemainderOps.frem(3.0f, Float.POSITIVE_INFINITY) == 3.0f,
              "frem finite % inf == dividend");
        check(Float.floatToRawIntBits(FloatRemainderOps.frem(-0.0f, 1.0f))
              == Float.floatToRawIntBits(-0.0f), "frem -0.0f % 1.0f is -0.0f");

        // No ArithmeticException for either instruction on a zero divisor.
        check(Double.isNaN(FloatRemainderOps.drem(d(1.0), d(0.0))), "drem zero divisor returns NaN");
        check(Float.isNaN(FloatRemainderOps.frem(f(1.0f), f(0.0f))), "frem zero divisor returns NaN");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
