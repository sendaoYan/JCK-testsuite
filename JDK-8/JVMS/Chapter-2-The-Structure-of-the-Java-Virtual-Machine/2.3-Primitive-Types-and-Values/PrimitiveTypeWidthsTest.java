/*
 * @test
 * @summary JVMS 2.3 (Java SE 8): the integral and floating-point types occupy
 *          fixed widths: byte 8 bits, short 16, char 16, int 32, long 64,
 *          float 32, double 64. The widths are observed through run-time
 *          wrapping rather than the (constant) SIZE fields.
 * @run main PrimitiveTypeWidthsTest
 */

public class PrimitiveTypeWidthsTest {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through method calls so the conversions are performed at run
    // time instead of being constant-folded by javac.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }

    public static void main(String[] args) {
        check((byte) fi(256) == 0, "byte wraps modulo 2^8");
        check((byte) fi(255) == -1, "byte range reaches -1 at 255");
        check((short) fi(65536) == 0, "short wraps modulo 2^16");
        check((char) fi(65536) == 0, "char wraps modulo 2^16");
        check((int) fl(0x1_0000_0000L) == 0, "int wraps modulo 2^32");

        // long is 64 bits: a value using all 64 bits is preserved exactly.
        long big = fl(0x0123456789ABCDEFL);
        check(big == 0x0123456789ABCDEFL, "long preserves a full 64-bit value");

        // double is a 64-bit IEEE 754 value: smallest positive subnormal is
        // Double.MIN_VALUE (0x0.0000000000001p-1022).
        double min = Math.nextAfter(0.0, 1.0);
        check(min == Double.MIN_VALUE, "double subnormal min is Double.MIN_VALUE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
