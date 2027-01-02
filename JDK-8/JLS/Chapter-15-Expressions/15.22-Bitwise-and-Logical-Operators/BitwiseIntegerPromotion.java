/*
 * @test
 * @summary JLS 15.22.1 (Java SE 8): when both operands of &, ^, or | are
 *          convertible to a primitive integral type, binary numeric promotion
 *          is performed and the expression has the promoted type (so byte &
 *          byte has type int); the result values follow bitwise AND/XOR/OR.
 * @run main BitwiseIntegerPromotion
 */

public class BitwiseIntegerPromotion {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object andBytes(byte a, byte b) { return a & b; }
    static Object orShorts(short a, short b) { return a | b; }
    static Object xorChars(char a, char b) { return a ^ b; }

    static int band(int a, int b) { return a & b; }
    static int bxor(int a, int b) { return a ^ b; }
    static int bor(int a, int b) { return a | b; }

    public static void main(String[] args) {
        Object o = andBytes((byte) 1, (byte) 3);
        check(o instanceof Integer && ((Integer) o) == 1,
              "byte & byte has promoted type int");
        Object o2 = orShorts((short) 0x00ff, (short) 0x0f00);
        check(o2 instanceof Integer && ((Integer) o2) == 0x0fff,
              "short | short has promoted type int");
        Object o3 = xorChars('a', (char) 0x0f);
        check(o3 instanceof Integer && ((Integer) o3) == ('a' ^ 0x0f),
              "char ^ char has promoted type int");

        // int q = (byte)1 & (byte)2 compiles and its type is int.
        int q = ((byte) 1) & ((byte) 2);
        check(q == 0, "(byte)1 & (byte)2 == 0 as int");

        check(band(0xff00, 0xf0f0) == 0xf000, "0xff00 & 0xf0f0 == 0xf000");
        check(bxor(0xff00, 0xf0f0) == 0x0ff0, "0xff00 ^ 0xf0f0 == 0x0ff0");
        check(bor(0xff00, 0xf0f0) == 0xfff0, "0xff00 | 0xf0f0 == 0xfff0");

        check(band((int) 0xffL, (int) 0x0fL) == 0x0f, "int bitwise results");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
