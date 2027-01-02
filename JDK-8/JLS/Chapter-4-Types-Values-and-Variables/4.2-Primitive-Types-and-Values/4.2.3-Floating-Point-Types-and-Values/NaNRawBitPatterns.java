/*
 * @test
 * @summary JLS 4.2.3 (Java SE 8): IEEE 754 allows multiple distinct NaN
 *          values; Float.floatToRawIntBits and Double.doubleToRawLongBits
 *          enable the programmer to distinguish between NaN values.
 * @run main NaNRawBitPatterns
 */

public class NaNRawBitPatterns {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        int fp1 = 0x7fc00001;
        int fp2 = 0x7fc00002;
        float f1 = Float.intBitsToFloat(fp1);
        float f2 = Float.intBitsToFloat(fp2);
        check(Float.isNaN(f1) && Float.isNaN(f2), "float NaN values");
        check(Float.floatToRawIntBits(f1) == fp1, "raw bits preserve float NaN 1");
        check(Float.floatToRawIntBits(f2) == fp2, "raw bits preserve float NaN 2");
        check(Float.floatToRawIntBits(f1) != Float.floatToRawIntBits(f2),
                "distinct float NaN bit patterns remain distinct");

        long dp1 = 0x7ff8000000000001L;
        long dp2 = 0x7ff8000000000002L;
        double d1 = Double.longBitsToDouble(dp1);
        double d2 = Double.longBitsToDouble(dp2);
        check(Double.isNaN(d1) && Double.isNaN(d2), "double NaN values");
        check(Double.doubleToRawLongBits(d1) == dp1, "raw bits preserve double NaN 1");
        check(Double.doubleToRawLongBits(d2) == dp2, "raw bits preserve double NaN 2");
        check(Double.doubleToRawLongBits(d1) != Double.doubleToRawLongBits(d2),
                "distinct double NaN bit patterns remain distinct");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
