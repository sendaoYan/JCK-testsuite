/*
 * @test
 * @summary JLS 4.11 (Java SE 8, Example 4.11-1): usage of a type in
 *          declarations and expressions; the example MiscMath class compiles
 *          and its methods run.
 * @run main MiscMathExample
 */

import java.util.Random;
import java.util.Collection;
import java.util.ArrayList;

class MiscMath<T extends Number> {
    int divisor;
    MiscMath(int divisor) { this.divisor = divisor; }
    float ratio(long l) {
        try {
            l /= divisor;
        } catch (Exception e) {
            if (e instanceof ArithmeticException)
                l = Long.MAX_VALUE;
            else
                l = 0;
        }
        return (float) l;
    }
    double gausser() {
        Random r = new Random();
        double[] val = new double[2];
        val[0] = r.nextGaussian();
        val[1] = r.nextGaussian();
        return (val[0] + val[1]) / 2;
    }
    Collection<Number> fromArray(Number[] na) {
        Collection<Number> cn = new ArrayList<Number>();
        for (Number n : na) cn.add(n);
        return cn;
    }
    <S> void loop(S s) { this.<S>loop(s); }
}

public class MiscMathExample {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        MiscMath<Number> m = new MiscMath<Number>(2);
        check(m.ratio(10L) == 5.0f, "ratio uses divisor");
        Collection<Number> cn = m.fromArray(new Number[] { Integer.valueOf(1), Double.valueOf(2.5) });
        check(cn.size() == 2, "fromArray");
        double g = m.gausser();
        check(!Double.isNaN(g) && !Double.isInfinite(g), "gausser returns finite average");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
