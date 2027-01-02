/*
 * @test
 * @summary JLS 5.1.3 (Java SE 8): narrowing of a floating-point number to an
 *          integral type T takes two steps: first to int (or long if T is
 *          long), rounding toward zero, clamping out-of-range values to
 *          min/max, and mapping NaN to 0; then, if T is byte, short, or char,
 *          narrowing the int result. Also covers float<->double narrowing.
 * @run main NarrowingFloatToIntegral
 */

public class NarrowingFloatToIntegral {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through methods so javac cannot constant-fold the casts.
    static float ff(float f) { return f; }
    static double dd(double d) { return d; }

    public static void main(String[] args) {
        // Two-step float/double -> byte/short/char
        check((byte) ff(300.5f) == 44, "(byte) 300.5f: int 300, then low 8 bits");
        check((char) dd(-1.5) == 0xffff, "(char) -1.5: int -1, then low 16 bits");
        check((short) ff(Float.NaN) == 0, "(short) Float.NaN -> 0");
        check((byte) ff(1e20f) == -1, "(byte) 1e20f: int MAX, then low 8 bits");
        check((short) dd(1e20) == -1, "(short) 1e20: int MAX, then low 16 bits");

        // float/double -> int/long: clamp and NaN
        check((long) ff(1e20f) == Long.MAX_VALUE, "(long) 1e20f clamps to Long.MAX_VALUE");
        check((long) ff(Float.NEGATIVE_INFINITY) == Long.MIN_VALUE, "(long) -Inf");
        check((long) ff(Float.POSITIVE_INFINITY) == Long.MAX_VALUE, "(long) +Inf");
        check((long) ff(Float.NaN) == 0L, "(long) Float.NaN -> 0");
        check((int) ff(Float.POSITIVE_INFINITY) == Integer.MAX_VALUE, "(int) +Inf");
        check((int) ff(Float.NaN) == 0, "(int) NaN");
        check((long) dd(Double.NaN) == 0L, "(long) Double.NaN -> 0");

        // double -> float narrowing (IEEE 754 rounding)
        check(Float.isNaN((float) dd(Double.NaN)), "double NaN -> float NaN");
        check((float) dd(Double.NEGATIVE_INFINITY) == Float.NEGATIVE_INFINITY, "double -Inf -> float -Inf");
        check((float) dd(Double.POSITIVE_INFINITY) == Float.POSITIVE_INFINITY, "double +Inf -> float +Inf");
        check((float) dd(1e-50) == 0.0f, "double underflows to float zero");
        check((float) dd(-1e100) == Float.NEGATIVE_INFINITY, "double too large -> float -Inf");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
