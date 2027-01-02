/*
 * @test
 * @summary JLS 15.20.1 (Java SE 8): positive zero and negative zero are
 *          considered equal, so -0.0 < 0.0 is false but -0.0 <= 0.0 is true;
 *          negative infinity is less than all finite values and positive
 *          infinity greater than all finite values; any comparison with NaN
 *          is false.
 * @run main RelationalSignedZeroAndInfinity
 */

public class RelationalSignedZeroAndInfinity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Identity methods prevent javac from constant-folding the comparisons.
    static double d(double v) { return v; }
    static float f(float v) { return v; }

    public static void main(String[] args) {
        double nz = d(-0.0);
        double pz = d(0.0);
        check(!(nz < pz), "-0.0 < 0.0 is false");
        check(nz <= pz, "-0.0 <= 0.0 is true");
        check(nz >= pz, "-0.0 >= 0.0 is true");
        check(!(nz > pz), "-0.0 > 0.0 is false");
        check(!(pz < nz), "0.0 < -0.0 is false");

        float fnz = f(-0.0f);
        float fpz = f(0.0f);
        check(!(fnz < fpz), "float -0.0 < 0.0 is false");
        check(fnz <= fpz, "float -0.0 <= 0.0 is true");

        double negInf = Double.NEGATIVE_INFINITY;
        double posInf = Double.POSITIVE_INFINITY;
        check(negInf < -Double.MAX_VALUE, "-Inf < -MAX_VALUE");
        check(negInf < Double.MIN_VALUE, "-Inf < MIN_VALUE");
        check(posInf > Double.MAX_VALUE, "+Inf > MAX_VALUE");
        check(-Double.MAX_VALUE < Double.MAX_VALUE, "finite ordering");
        check(!(posInf < posInf), "+Inf is not less than itself");
        check(posInf >= posInf, "+Inf >= +Inf");
        check(negInf <= negInf, "-Inf <= -Inf");

        float fnegInf = Float.NEGATIVE_INFINITY;
        float fposInf = Float.POSITIVE_INFINITY;
        check(fnegInf < -Float.MAX_VALUE, "float -Inf < -MAX_VALUE");
        check(fposInf > Float.MAX_VALUE, "float +Inf > MAX_VALUE");

        double nan = d(Double.NaN);
        check(!(nan < pz), "NaN < 0 is false");
        check(!(nan <= pz), "NaN <= 0 is false");
        check(!(nan > pz), "NaN > 0 is false");
        check(!(nan >= pz), "NaN >= 0 is false");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
