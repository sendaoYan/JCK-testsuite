/*
 * @test
 * @summary JLS 4.2.3 (Java SE 8, Table 4.2.3-A): float has N=24, K=8,
 *          Emax=127, Emin=-126; double has N=53, K=11, Emax=1023, Emin=-1022;
 *          except for NaN floating-point values are ordered.
 * @run main FloatingPointFormatParameters
 */

public class FloatingPointFormatParameters {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        check(Float.MAX_EXPONENT == 127 && Float.MIN_EXPONENT == -126,
                "float Emax/Emin");
        check(Double.MAX_EXPONENT == 1023 && Double.MIN_EXPONENT == -1022,
                "double Emax/Emin");
        // N=24 for float, N=53 for double: ulp(1.0) = 2^-(N-1).
        check(Math.ulp(1.0) == Math.pow(2.0, -52), "double precision N=53");
        check(Math.ulp(1.0f) == (float) Math.pow(2.0, -23), "float precision N=24");

        // Ordering of floating-point values (except NaN).
        check(Double.NEGATIVE_INFINITY < -Double.MAX_VALUE, "-inf < -MAX");
        check(-Double.MAX_VALUE < -0.0, "-MAX < -0.0");
        check(0.0 == -0.0, "+0.0 == -0.0");
        check(-Double.MIN_VALUE < 0.0, "-MIN_VALUE < 0.0");
        check(Double.MIN_VALUE > 0.0, "MIN_VALUE > 0.0");
        check(Double.MAX_VALUE < Double.POSITIVE_INFINITY, "MAX < +inf");
        check(Float.NEGATIVE_INFINITY < -Float.MAX_VALUE
                && Float.MAX_VALUE < Float.POSITIVE_INFINITY, "float ordering");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
