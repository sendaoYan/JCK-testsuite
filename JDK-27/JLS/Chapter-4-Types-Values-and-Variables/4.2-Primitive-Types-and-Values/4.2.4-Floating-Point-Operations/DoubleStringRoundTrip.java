/*
 * @test
 * @summary JLS 4.2.4: string concatenation converts a floating-point operand
 *          to a String in decimal form without information loss, so parsing
 *          the resulting string reproduces the original double.
 * @run main DoubleStringRoundTrip
 */

import java.util.Random;

public class DoubleStringRoundTrip {
    public static void main(String[] args) {
        double[] fixed = {
            0.0, -0.0, 1.0, -1.0, Double.MIN_VALUE, Double.MAX_VALUE,
            Double.MIN_NORMAL, 1e-300, 1e300, Math.PI, 12345.6,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
        };
        for (double d : fixed) {
            roundTrip(d);
        }
        Random r = new Random(42);
        for (int i = 0; i < 200; i++) {
            double d = Double.longBitsToDouble(r.nextLong());
            if (Double.isNaN(d)) continue;
            roundTrip(d);
        }
        if (!Double.isNaN(Double.parseDouble("" + Double.NaN))) {
            throw new AssertionError("NaN round trip");
        }
        System.out.println("PASS");
    }

    static void roundTrip(double d) {
        String s = "" + d;
        double parsed = Double.parseDouble(s);
        if (Double.doubleToRawLongBits(parsed) != Double.doubleToRawLongBits(d)) {
            throw new AssertionError("lossy conversion for " + d + " -> " + s);
        }
    }
}
