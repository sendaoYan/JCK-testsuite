/*
 * @test
 * @summary JLS 15.17.2 (Java SE 8): division of a finite value by an infinity
 *          results in a signed zero (positive if operands have the same sign,
 *          negative if they have different signs); division of an infinity by
 *          an infinity results in NaN.
 * @run main FloatDivisionSpecialValues
 */

public class FloatDivisionSpecialValues {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double div(double a, double b) { return a / b; }
    static float fdiv(float a, float b) { return a / b; }
    static long bits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        double inf = Double.POSITIVE_INFINITY;
        double ninf = Double.NEGATIVE_INFINITY;

        double a = div(1.0, inf);
        check(a == 0.0 && bits(a) == 0L, "1.0 / +Inf == +0.0");
        double b = div(-1.0, inf);
        check(b == 0.0 && bits(b) == bits(-0.0), "-1.0 / +Inf == -0.0");
        double c = div(1.0, ninf);
        check(c == 0.0 && bits(c) == bits(-0.0), "1.0 / -Inf == -0.0");
        double d = div(-1.0, ninf);
        check(d == 0.0 && bits(d) == 0L, "-1.0 / -Inf == +0.0");
        double e = div(Double.MAX_VALUE, ninf);
        check(e == 0.0 && bits(e) == bits(-0.0), "MAX_VALUE / -Inf == -0.0");

        check(Double.isNaN(div(inf, inf)), "+Inf / +Inf == NaN");
        check(Double.isNaN(div(ninf, inf)), "-Inf / +Inf == NaN");
        check(Double.isNaN(div(inf, ninf)), "+Inf / -Inf == NaN");
        check(Double.isNaN(div(ninf, ninf)), "-Inf / -Inf == NaN");

        float finf = Float.POSITIVE_INFINITY;
        float fninf = Float.NEGATIVE_INFINITY;
        float fa = fdiv(2.0f, finf);
        check(fa == 0.0f && fbits(fa) == 0, "float 2.0f / +Inf == +0.0f");
        float fb = fdiv(-2.0f, finf);
        check(fb == 0.0f && fbits(fb) == fbits(-0.0f), "float -2.0f / +Inf == -0.0f");
        check(Float.isNaN(fdiv(finf, finf)), "float +Inf / +Inf == NaN");
        check(Float.isNaN(fdiv(fninf, finf)), "float -Inf / +Inf == NaN");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
