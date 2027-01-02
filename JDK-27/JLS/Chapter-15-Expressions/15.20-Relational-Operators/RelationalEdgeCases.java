/*
 * @test
 * @summary JLS 15.20.1/15.20.2: -0.0 < 0.0 is false while -0.0 <= 0.0 is
 *          true; infinities are ordered outside all finite values; null
 *          instanceof ReferenceType is false; and x instanceof
 *          ArrayList<Integer> is legal for a List<Integer> x (Example
 *          15.20.2-1 Test2).
 * @run main RelationalEdgeCases
 */

import java.util.ArrayList;
import java.util.List;

public class RelationalEdgeCases {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static double d(double x) { return x; }

    public static void main(String[] args) {
        double negZero = d(-0.0);
        double posZero = d(0.0);
        check(!(negZero < posZero), "-0.0 < 0.0 is false");
        check(negZero <= posZero, "-0.0 <= 0.0 is true");
        check(negZero >= posZero, "-0.0 >= 0.0 is true");
        check(!(negZero > posZero), "-0.0 > 0.0 is false");

        double posInf = Double.POSITIVE_INFINITY;
        double negInf = Double.NEGATIVE_INFINITY;
        check(posInf > Double.MAX_VALUE, "+Inf > MAX_VALUE");
        check(negInf < -Double.MAX_VALUE, "-Inf < -MAX_VALUE");
        check(1 == 1.0, "1 == 1.0");

        List<Integer> x = new ArrayList<>();
        check(x instanceof ArrayList<Integer>,
                "List<Integer> instanceof ArrayList<Integer>");
        check(!(null instanceof String), "null instanceof String is false");
        check(!(x instanceof java.util.LinkedList),
                "x instanceof LinkedList is false");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
