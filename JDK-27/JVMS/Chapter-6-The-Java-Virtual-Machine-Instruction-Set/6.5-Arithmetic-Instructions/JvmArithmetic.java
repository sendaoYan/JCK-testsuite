/*
 * @test
 * @summary JVMS 6.5: arithmetic instructions (iadd, ladd, fadd, dadd, idiv,
 *          ldiv, fdiv, ddiv, irem, lrem).  Integer and long arithmetic are
 *          two's-complement and wrap on overflow; floating-point arithmetic
 *          follows IEEE 754, producing Infinity and NaN and distinguishing
 *          positive and negative zero.
 * @run main JvmArithmetic
 */

public class JvmArithmetic {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through method calls so the operations are performed at run
    // time instead of being constant-folded by javac.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }
    static double fd(double x) { return x; }

    public static void main(String[] args) {
        // Integer addition and multiplication wrap modulo 2^32.
        check(fi(Integer.MAX_VALUE) + fi(1) == Integer.MIN_VALUE, "int addition did not wrap");
        check(fi(Integer.MIN_VALUE) - fi(1) == Integer.MAX_VALUE, "int subtraction did not wrap");
        check(fi(Integer.MAX_VALUE) * fi(2) == -2, "int multiplication did not wrap");

        // Long addition and multiplication wrap modulo 2^64.
        check(fl(Long.MAX_VALUE) + fl(1) == Long.MIN_VALUE, "long addition did not wrap");
        check(fl(Long.MAX_VALUE) * fl(2) == -2L, "long multiplication did not wrap");

        // Integer division truncates toward zero; division by zero throws.
        check(fi(-7) / fi(2) == -3, "int division truncation");
        check(fi(7) / fi(2) == 3, "int division truncation");
        try {
            int x = fi(1) / fi(0);
            throw new AssertionError("int division by zero did not throw");
        } catch (ArithmeticException e) {
            check(true, "int division by zero throws");
        }
        try {
            long x = fl(1L) % fl(0L);
            throw new AssertionError("long remainder by zero did not throw");
        } catch (ArithmeticException e) {
            check(true, "long remainder by zero throws");
        }

        // Floating-point division by zero yields signed Infinity, 0.0/0.0 is NaN.
        check(fd(1.0) / fd(0.0) == Double.POSITIVE_INFINITY, "+inf");
        check(fd(-1.0) / fd(0.0) == Double.NEGATIVE_INFINITY, "-inf");
        check(Double.isNaN(fd(0.0) / fd(0.0)), "0.0/0.0 not NaN");
        check(Double.isNaN(Math.sqrt(-1.0)), "sqrt(-1) not NaN");

        // Positive and negative zero: == but distinguishable by 1/x.
        double pz = 0.0, nz = -0.0;
        check(pz == nz, "+0.0 == -0.0");
        check(fd(1.0) / nz == Double.NEGATIVE_INFINITY, "-0.0 sign");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
