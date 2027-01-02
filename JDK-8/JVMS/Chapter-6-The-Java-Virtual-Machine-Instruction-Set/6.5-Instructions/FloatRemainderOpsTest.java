/*
 * @test
 * @summary JVMS 6.5: drem and frem compute the remainder with a truncating
 *          quotient (like fmod), not the IEEE rounding remainder: -5.5 drem
 *          2.0 == -1.5 (Math.IEEEremainder gives 0.5), 5.5 drem -2.0 == 1.5,
 *          NaN operands give NaN, an infinite dividend or zero divisor gives
 *          NaN, a finite dividend with an infinite divisor returns the
 *          dividend, a zero dividend preserves its sign, and neither throws.
 * @compile FloatRemainderOps.jasm
 * @run main FloatRemainderOpsTest
 */

public class FloatRemainderOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // drem matrix
        check(FloatRemainderOps.drem(-5.5, 2.0) == -1.5, "drem -5.5 % 2.0 == -1.5");
        check(Math.IEEEremainder(-5.5, 2.0) == 0.5,
              "Math.IEEEremainder(-5.5, 2.0) is 0.5 (contrast with drem)");
        check(FloatRemainderOps.drem(5.5, -2.0) == 1.5, "drem 5.5 % -2.0 == 1.5");
        check(FloatRemainderOps.drem(7.5, 2.0) == 1.5, "drem 7.5 % 2.0 == 1.5");
        check(Double.isNaN(FloatRemainderOps.drem(Double.NaN, 2.0)), "drem NaN dividend");
        check(Double.isNaN(FloatRemainderOps.drem(2.0, Double.NaN)), "drem NaN divisor");
        check(Double.isNaN(FloatRemainderOps.drem(Double.POSITIVE_INFINITY, 2.0)),
              "drem inf dividend -> NaN");
        check(Double.isNaN(FloatRemainderOps.drem(2.0, 0.0)), "drem zero divisor -> NaN");
        check(FloatRemainderOps.drem(2.5, Double.POSITIVE_INFINITY) == 2.5,
              "drem finite % inf == dividend");
        check(Double.doubleToLongBits(FloatRemainderOps.drem(-0.0, 1.0))
              == Double.doubleToLongBits(-0.0), "drem -0.0 % 1.0 preserves -0.0 sign");

        // frem matrix
        check(FloatRemainderOps.frem(-5.5f, 2.0f) == -1.5f, "frem -5.5f % 2.0f == -1.5f");
        check(Math.IEEEremainder(-5.5f, 2.0f) == 0.5,
              "Math.IEEEremainder(-5.5f, 2.0f) is 0.5 (contrast with frem)");
        check(FloatRemainderOps.frem(5.5f, -2.0f) == 1.5f, "frem 5.5f % -2.0f == 1.5f");
        check(FloatRemainderOps.frem(7.5f, 2.0f) == 1.5f, "frem 7.5f % 2.0f == 1.5f");
        check(Float.isNaN(FloatRemainderOps.frem(Float.NaN, 2.0f)), "frem NaN dividend");
        check(Float.isNaN(FloatRemainderOps.frem(2.0f, Float.NaN)), "frem NaN divisor");
        check(Float.isNaN(FloatRemainderOps.frem(Float.POSITIVE_INFINITY, 2.0f)),
              "frem inf dividend -> NaN");
        check(Float.isNaN(FloatRemainderOps.frem(2.0f, 0.0f)), "frem zero divisor -> NaN");
        check(FloatRemainderOps.frem(3.0f, Float.POSITIVE_INFINITY) == 3.0f,
              "frem finite % inf == dividend");
        check(Float.floatToIntBits(FloatRemainderOps.frem(-0.0f, 1.0f))
              == Float.floatToIntBits(-0.0f), "frem -0.0f % 1.0f preserves -0.0f sign");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
