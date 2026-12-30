/*
 * @test
 * @summary JLS 15.16 (with 5.1.3) (Java SE 8): narrowing a floating-point value
 *          to an integral type rounds toward zero; NaN becomes 0, values beyond
 *          the target range clamp to the nearest extreme, and double->float
 *          overflow yields infinity.
 * @run main CastFloatDoubleToIntClamp
 */

public class CastFloatDoubleToIntClamp {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through method calls so the casts are performed at run time
    // instead of being constant-folded by javac.
    static double fd(double d) { return d; }
    static float ff(float f) { return f; }

    public static void main(String[] args) {
        check((int) fd(3.99) == 3, "double->int truncates");
        check((int) fd(-3.99) == -3, "double->int negative truncates");
        check((int) fd(Double.NaN) == 0, "NaN -> 0");
        check((int) fd(Double.POSITIVE_INFINITY) == Integer.MAX_VALUE, "+Inf -> MAX_VALUE");
        check((int) fd(Double.NEGATIVE_INFINITY) == Integer.MIN_VALUE, "-Inf -> MIN_VALUE");
        check((int) fd(2147483647.0) == 2147483647, "exact MAX_VALUE");
        check((int) fd(2147483648.0) == Integer.MAX_VALUE, "above MAX clamps to MAX_VALUE");
        check((int) fd(-2147483649.0) == Integer.MIN_VALUE, "below MIN clamps to MIN_VALUE");

        check((long) fd(Double.NaN) == 0L, "NaN -> 0L");
        check((long) fd(Double.POSITIVE_INFINITY) == Long.MAX_VALUE, "+Inf -> Long.MAX_VALUE");
        check((long) fd(Double.NEGATIVE_INFINITY) == Long.MIN_VALUE, "-Inf -> Long.MIN_VALUE");

        check((int) ff(1.5f) == 1, "float->int truncates");
        check((int) ff(Float.NaN) == 0, "float NaN -> 0");
        check((int) ff(Float.POSITIVE_INFINITY) == Integer.MAX_VALUE, "float +Inf -> MAX_VALUE");

        check((float) fd(Double.MAX_VALUE) == Float.POSITIVE_INFINITY, "double MAX -> float Inf");
        check((float) fd(1.0e40) == Float.POSITIVE_INFINITY, "double overflow -> float Inf");
        check((float) fd(1.0e-46) == 0.0f, "double underflow -> 0.0f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
