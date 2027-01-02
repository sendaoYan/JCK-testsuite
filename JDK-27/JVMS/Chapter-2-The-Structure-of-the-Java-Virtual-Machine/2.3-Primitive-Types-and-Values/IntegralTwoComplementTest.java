/*
 * @test
 * @summary JVMS 2.3.1: the integral types byte, short, int and long are
 *          two's-complement values of 8, 16, 32 and 64 bits and char is an
 *          unsigned 16-bit value.  Arithmetic wraps modulo 2^32/2^64,
 *          narrowing conversions truncate and sign-extend, and char
 *          conversions zero-extend.
 * @run main IntegralTwoComplementTest
 */

public class IntegralTwoComplementTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route through parameters so javac does not constant-fold.
    static int subInt(int a, int b) { return a - b; }
    static long subLong(long a, long b) { return a - b; }
    static byte toByte(int v) { return (byte) v; }
    static short toShort(int v) { return (short) v; }
    static char toChar(int v) { return (char) v; }
    static int fromChar(char c) { return c; }

    public static void main(String[] args) {
        // (a) two's-complement wraparound.
        check(subInt(Integer.MIN_VALUE, 1) == Integer.MAX_VALUE,
                "Integer.MIN_VALUE - 1 wraps to Integer.MAX_VALUE");
        check(subLong(Long.MIN_VALUE, 1L) == Long.MAX_VALUE,
                "Long.MIN_VALUE - 1 wraps to Long.MAX_VALUE");
        check(subInt(Integer.MAX_VALUE, -1) == Integer.MIN_VALUE,
                "Integer.MAX_VALUE + 1 wraps to Integer.MIN_VALUE");

        // (b) narrowing truncates and preserves the sign bit.
        check(toByte(0x80) == -128, "(byte) 0x80 == -128");
        check(toByte(0xFF) == -1, "(byte) 0xFF == -1");
        check(toByte(0x180) == -128, "(byte) 0x180 truncates to -128");
        check(toShort(0x8000) == -32768, "(short) 0x8000 == -32768");
        check(toShort(0xFFFF) == -1, "(short) 0xFFFF == -1");

        // (c) char is unsigned 16-bit and conversions from char zero-extend.
        check(toChar(-1) == 65535, "(char) -1 == 65535");
        check(fromChar(toChar(0xFFFF)) == 65535, "(int)(char) 0xFFFF == 65535");
        check(fromChar(toChar(0x8000)) == 32768, "(int)(char) 0x8000 == 32768 (zero-extended)");

        // (d) 32-bit / 64-bit two's-complement bit strings.
        check(Integer.toBinaryString(-1).length() == 32,
                "Integer.toBinaryString(-1) has 32 bits");
        check(Integer.toBinaryString(-1).equals("11111111111111111111111111111111"),
                "Integer.toBinaryString(-1) is all ones");
        check(Long.toBinaryString(-1L).length() == 64,
                "Long.toBinaryString(-1L) has 64 bits");
        check(Integer.toBinaryString(Integer.MIN_VALUE)
                .equals("10000000000000000000000000000000"),
                "Integer.MIN_VALUE is the 32-bit sign bit");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
