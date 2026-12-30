/*
 * @test
 * @summary JLS 5.1.3 (Java SE 8): narrowing primitive conversions require a cast
 *          and truncate toward zero or to the low-order bits of the value.
 * @run main NarrowingPrimitive
 */

public class NarrowingPrimitive {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through method calls so the casts below are performed at run
    // time, not constant-folded away by javac.
    static double fd(double d) { return d; }
    static long fl(long l) { return l; }
    static int fi(int i) { return i; }

    public static void main(String[] args) {
        check((int) fd(3.99) == 3, "double -> int truncates toward zero");
        check((int) fd(-3.99) == -3, "negative truncation toward zero");
        check((long) fd(1.5) == 1L, "double -> long");

        check((byte) fi(300) == 44, "int -> byte takes low 8 bits (300 & 0xFF = 44)");
        check((short) fi(65536) == 0, "int -> short wraps");
        check((char) fi(66) == 'B', "int -> char");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
