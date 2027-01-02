/*
 * @test
 * @summary JVMS 2.3/2.3.1/2.3.2 (Java SE 8): the integral and floating-point
 *          types occupy fixed widths (byte 8, short 16, char 16, int 32,
 *          long 64, float 32, double 64), have the stated ranges with
 *          two's-complement wrap-around, and default to zero / +0.0 / false /
 *          null; floating-point values include NaN, signed zeros and
 *          infinities with IEEE 754 comparison rules.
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
    static float ff(float x) { return x; }
    static double fd(double x) { return x; }

    static class Defaults {
        byte b; short s; char c; int i; long l; float f; double d;
        boolean z; Object o;
    }

    public static void main(String[] args) {
        // JVMS 2.3.1: integral ranges and widths.
        check((byte) fi(127) == 127 && (byte) fi(-128) == -128,
                "byte range is -128..127");
        check((byte) fi(128) == -128 && (byte) fi(255) == -1 && (byte) fi(256) == 0,
                "byte wraps modulo 2^8");
        check((short) fi(32767) == 32767 && (short) fi(-32768) == -32768,
                "short range is -32768..32767");
        check((short) fi(32768) == -32768 && (short) fi(65536) == 0,
                "short wraps modulo 2^16");
        check((char) fi(0) == 0 && (char) fi(65535) == 65535 && (char) fi(65536) == 0,
                "char range is 0..65535 and wraps modulo 2^16");
        check((char) fi(-1) == 65535, "char is unsigned 16-bit");
        check((int) fl(Integer.MAX_VALUE) == Integer.MAX_VALUE
                && (int) fl(Integer.MIN_VALUE) == Integer.MIN_VALUE,
                "int range is -2^31..2^31-1");
        check((int) fl(0x1_0000_0000L) == 0 && (int) fl(0xffffffffL) == -1,
                "int wraps modulo 2^32");
        check(fl(Long.MAX_VALUE) == Long.MAX_VALUE
                && fl(Long.MIN_VALUE) == Long.MIN_VALUE
                && fl(0x0123456789ABCDEFL) == 0x0123456789ABCDEFL,
                "long is a full 64-bit two's-complement value");

        // JVMS 2.3.2: float/double are 32/64-bit IEEE 754 values.
        check(Float.floatToRawIntBits(ff(1.0f)) == 0x3f800000,
                "float is 32-bit IEEE 754 (1.0f bits)");
        check(Double.doubleToRawLongBits(fd(1.0)) == 0x3ff0000000000000L,
                "double is 64-bit IEEE 754 (1.0 bits)");
        double min = Math.nextAfter(0.0, 1.0);
        check(min == Double.MIN_VALUE, "double subnormal min is Double.MIN_VALUE");
        check(ff(Float.MAX_VALUE) == Float.MAX_VALUE
                && ff(2.0f) * ff(Float.MAX_VALUE) == Float.POSITIVE_INFINITY,
                "float overflows to +Infinity beyond 32-bit range");

        // JVMS 2.3: default values of fields (and array components).
        Defaults def = new Defaults();
        check(def.b == 0 && def.s == 0 && def.i == 0 && def.l == 0L,
                "integral fields default to zero");
        check(def.c == '\u0000', "char field defaults to the null code point");
        check(Float.floatToRawIntBits(def.f) == 0, "float field defaults to +0.0f");
        check(Double.doubleToRawLongBits(def.d) == 0L, "double field defaults to +0.0d");
        check(!def.z, "boolean field defaults to false");
        check(def.o == null, "reference field defaults to null");
        long[] la = new long[1];
        double[] da = new double[1];
        check(la[0] == 0L && Double.doubleToRawLongBits(da[0]) == 0L,
                "array components default to zero / +0.0");

        // JVMS 2.3.2: NaN, signed zeros and infinities.
        double zero = fd(0.0), negZero = fd(-0.0);
        double nan = zero / zero;
        check(Double.isNaN(nan), "0.0/0.0 produces NaN");
        check(zero == negZero, "+0.0 compares equal to -0.0");
        check(Double.doubleToRawLongBits(zero) != Double.doubleToRawLongBits(negZero),
                "sign bit distinguishes +0.0 from -0.0");
        check(1.0 / zero == Double.POSITIVE_INFINITY, "1.0/+0.0 is +Infinity");
        check(1.0 / negZero == Double.NEGATIVE_INFINITY, "1.0/-0.0 is -Infinity");
        check(nan != nan && !(nan == 0.0) && !(nan < 0.0) && !(nan > 0.0),
                "NaN is unordered and unequal to itself");
        float fzero = ff(0.0f), fnegZero = ff(-0.0f);
        float fnan = fzero / fzero;
        check(Float.isNaN(fnan), "0.0f/0.0f produces NaN");
        check(fzero == fnegZero, "+0.0f compares equal to -0.0f");
        check(1.0f / fzero == Float.POSITIVE_INFINITY, "1.0f/+0.0f is +Infinity");
        check(1.0f / fnegZero == Float.NEGATIVE_INFINITY, "1.0f/-0.0f is -Infinity");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
