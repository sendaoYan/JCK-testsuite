/*
 * @test
 * @summary JLS 4.2.4 (Java SE 8): string concatenation with a floating-point
 *          operand converts it to a String representing its value in decimal
 *          form without information loss; parsing the string reproduces the
 *          original float/double bit pattern.
 * @run main FloatingStringRoundTrip
 */

import java.util.Random;

public class FloatingStringRoundTrip {
    static int passed;

    public static void main(String[] args) {
        double[] fixedD = {
            0.0, -0.0, 1.0, -1.0, 0.1, Double.MIN_VALUE, Double.MAX_VALUE,
            Double.MIN_NORMAL, 1e-300, 1e300, Math.PI, 12345.6,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
        };
        for (double d : fixedD) roundTripD(d);

        float[] fixedF = {
            0.0f, -0.0f, 1.0f, -1.0f, 0.1f, Float.MIN_VALUE, Float.MAX_VALUE,
            Float.MIN_NORMAL, 1e-30f, 1e30f, 12345.6f,
            Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY
        };
        for (float f : fixedF) roundTripF(f);

        Random r = new Random(42);
        for (int i = 0; i < 200; i++) {
            double d = Double.longBitsToDouble(r.nextLong());
            if (!Double.isNaN(d)) roundTripD(d);
        }
        for (int i = 0; i < 200; i++) {
            float f = Float.intBitsToFloat(r.nextInt());
            if (!Float.isNaN(f)) roundTripF(f);
        }
        if (!Double.isNaN(Double.parseDouble("" + Double.NaN))) {
            throw new AssertionError("double NaN round trip");
        }
        if (!Float.isNaN(Float.parseFloat("" + Float.NaN))) {
            throw new AssertionError("float NaN round trip");
        }
        System.out.println("PASS (" + passed + " round trips)");
    }

    static void roundTripD(double d) {
        String s = "" + d;
        double parsed = Double.parseDouble(s);
        if (Double.doubleToRawLongBits(parsed) != Double.doubleToRawLongBits(d)) {
            throw new AssertionError("lossy double conversion for " + d + " -> " + s);
        }
        passed++;
    }

    static void roundTripF(float f) {
        String s = "" + f;
        float parsed = Float.parseFloat(s);
        if (Float.floatToRawIntBits(parsed) != Float.floatToRawIntBits(f)) {
            throw new AssertionError("lossy float conversion for " + f + " -> " + s);
        }
        passed++;
    }
}
