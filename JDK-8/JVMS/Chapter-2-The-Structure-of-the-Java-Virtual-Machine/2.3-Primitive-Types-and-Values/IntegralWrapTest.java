/*
 * @test
 * @summary JVMS 2.3.1 (Java SE 8): the integral types byte, short, int and long
 *          are signed two's-complement values in the ranges -2^(N-1)..2^(N-1)-1
 *          and char is an unsigned 16-bit value 0..65535; arithmetic wraps
 *          modulo 2^N with no overflow indication.  The wrap-around is checked
 *          both at the Java language level and with jasm iadd/ladd on the
 *          boundary values.
 * @compile IntegralWrap.jasm
 * @run main IntegralWrapTest
 */

public class IntegralWrapTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through methods so javac cannot constant-fold them.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }

    public static void main(String[] args) {
        // Value ranges (JVMS 2.3.1).
        check(Byte.MIN_VALUE == -128 && Byte.MAX_VALUE == 127,
                "byte range is -128..127");
        check(Short.MIN_VALUE == -32768 && Short.MAX_VALUE == 32767,
                "short range is -32768..32767");
        check(Integer.MIN_VALUE == -2147483648 && Integer.MAX_VALUE == 2147483647,
                "int range is -2^31..2^31-1");
        check(Long.MIN_VALUE == -9223372036854775808L
                && Long.MAX_VALUE == 9223372036854775807L,
                "long range is -2^63..2^63-1");
        check(Character.MIN_VALUE == 0 && Character.MAX_VALUE == 65535,
                "char range is 0..65535");

        // Narrowing conversions wrap modulo 2^N (two's complement / unsigned char).
        check((byte) fi(128) == -128 && (byte) fi(255) == -1,
                "(byte)128 wraps to -128");
        check((short) fi(32768) == -32768 && (short) fi(65535) == -1,
                "(short)32768 wraps to -32768");
        check((char) fi(-1) == '\uFFFF' && (char) fi(65536) == '\u0000',
                "char conversion is unsigned 16-bit modulo 2^16");

        // int and long addition/subtraction wrap modulo 2^32 / 2^64.
        check(fi(Integer.MAX_VALUE) + 1 == Integer.MIN_VALUE,
                "Integer.MAX_VALUE + 1 == Integer.MIN_VALUE");
        check(fi(Integer.MIN_VALUE) - 1 == Integer.MAX_VALUE,
                "Integer.MIN_VALUE - 1 == Integer.MAX_VALUE");
        check(fl(Long.MAX_VALUE) + 1L == Long.MIN_VALUE,
                "Long.MAX_VALUE + 1 == Long.MIN_VALUE");
        check(fl(Long.MIN_VALUE) - 1L == Long.MAX_VALUE,
                "Long.MIN_VALUE - 1 == Long.MAX_VALUE");

        // JVM iadd/ladd/lsub on the boundary values.
        check(IntegralWrap.iaddWrap(Integer.MAX_VALUE, 1) == Integer.MIN_VALUE,
                "iadd MAX_VALUE+1 wraps to MIN_VALUE");
        check(IntegralWrap.iaddWrap(Integer.MIN_VALUE, -1) == Integer.MAX_VALUE,
                "iadd MIN_VALUE-1 wraps to MAX_VALUE");
        check(IntegralWrap.laddWrap(Long.MAX_VALUE, 1L) == Long.MIN_VALUE,
                "ladd MAX_VALUE+1 wraps to MIN_VALUE");
        check(IntegralWrap.lsubWrap(Long.MIN_VALUE, 1L) == Long.MAX_VALUE,
                "lsub MIN_VALUE-1 wraps to MAX_VALUE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
