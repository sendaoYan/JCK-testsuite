/*
 * @test
 * @summary JLS 17.5.3 (Java SE 8), Example 17.5.3-1: reads of a final field
 *          may be reordered with modifications made outside the constructor,
 *          so A.f() may return -1, 0 or 1; and a final field initialized to a
 *          constant expression may not be observed to change after reflective
 *          modification because uses are replaced at compile time.
 * @run main FinalFieldAggressiveOptimization
 */

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class FinalFieldAggressiveOptimization {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class A {
        final int x;

        A() { x = 1; }

        int f() { return d(this, this); }

        int d(A a1, A a2) {
            int i = a1.x;
            g(a1);
            int j = a2.x;
            return j - i;
        }
    }

    static void g(A a) {
        try {
            Field f = A.class.getDeclaredField("x");
            f.setAccessible(true);
            f.setInt(a, 2);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    static final int X = 42;

    public static void main(String[] args) throws Exception {
        int r = new A().f();
        check(r == -1 || r == 0 || r == 1, "f() returns -1, 0 or 1, was " + r);

        Field fx = FinalFieldAggressiveOptimization.class.getDeclaredField("X");
        fx.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(fx, fx.getModifiers() & ~Modifier.FINAL);
        fx.setInt(null, 99);
        check(fx.getInt(null) == 99, "reflection changed the stored final field");
        check(X == 42, "constant final field direct read still sees compile-time constant 42");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
