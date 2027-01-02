/*
 * @test
 * @summary JLS 15.18.2 (Java SE 8): floating-point addition and subtraction
 *          special cases: +Inf + -Inf is NaN; same-sign infinities yield that
 *          infinity; the sum of two zeros of opposite sign is positive zero;
 *          the sum of two zeros of the same sign is that zero; for floating
 *          point 0.0 - x is not the same as -x when x is +0.0 (0.0 - 0.0 is
 *          +0.0 while -(0.0) is -0.0); and a - b == a + (-b).
 * @run main FloatAdditionSpecialValues
 */

public class FloatAdditionSpecialValues {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double add(double a, double b) { return a + b; }
    static double sub(double a, double b) { return a - b; }
    static double neg(double x) { return -x; }
    static float fadd(float a, float b) { return a + b; }
    static float fsub(float a, float b) { return a - b; }
    static long bits(double v) { return Double.doubleToRawLongBits(v); }
    static int fbits(float v) { return Float.floatToRawIntBits(v); }

    public static void main(String[] args) {
        double inf = Double.POSITIVE_INFINITY;
        double ninf = Double.NEGATIVE_INFINITY;

        check(Double.isNaN(add(inf, ninf)), "+Inf + -Inf == NaN");
        check(add(inf, inf) == inf, "+Inf + +Inf == +Inf");
        check(add(ninf, ninf) == ninf, "-Inf + -Inf == -Inf");
        check(add(inf, 1.0) == inf, "+Inf + finite == +Inf");

        double opp = add(-0.0, 0.0);
        check(opp == 0.0 && bits(opp) == 0L, "-0.0 + 0.0 == +0.0");
        double opp2 = add(0.0, -0.0);
        check(opp2 == 0.0 && bits(opp2) == 0L, "0.0 + -0.0 == +0.0");
        double sameNeg = add(-0.0, -0.0);
        check(bits(sameNeg) == bits(-0.0), "-0.0 + -0.0 == -0.0");
        double samePos = add(0.0, 0.0);
        check(bits(samePos) == 0L, "0.0 + 0.0 == +0.0");

        // Subtraction from zero versus negation for +0.0 and -0.0.
        double pz = 0.0;
        double nz = -0.0;
        double subPz = sub(0.0, pz);
        check(bits(subPz) == 0L, "0.0 - (+0.0) == +0.0");
        check(bits(neg(pz)) == bits(-0.0), "-(+0.0) == -0.0");
        check(1.0 / subPz == Double.POSITIVE_INFINITY, "1.0 / (0.0 - 0.0) == +Inf");
        check(1.0 / neg(pz) == Double.NEGATIVE_INFINITY, "1.0 / -(0.0) == -Inf");
        double subNz = sub(0.0, nz);
        check(bits(subNz) == 0L, "0.0 - (-0.0) == +0.0");
        check(bits(neg(nz)) == 0L, "-(-0.0) == +0.0");
        double subPosNeg = sub(pz, nz);
        check(bits(subPosNeg) == 0L, "0.0 - -0.0 == +0.0");

        double[] vals = { 1.5, -2.25, 0.1, -0.5, 1e10, -1e-10 };
        for (double x : vals) {
            for (double y : vals) {
                check(sub(x, y) == add(x, neg(y)), "a - b == a + (-b) for " + x + "," + y);
            }
        }

        float finf = Float.POSITIVE_INFINITY;
        float fninf = Float.NEGATIVE_INFINITY;
        check(Float.isNaN(fadd(finf, fninf)), "float +Inf + -Inf == NaN");
        float fopp = fadd(-0.0f, 0.0f);
        check(fopp == 0.0f && fbits(fopp) == 0, "float -0.0f + 0.0f == +0.0f");
        float fsub0 = fsub(0.0f, 0.0f);
        check(fbits(fsub0) == 0 && fbits(-(0.0f)) == fbits(-0.0f),
              "float 0.0f - 0.0f == +0.0f while -0.0f is negative zero");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
