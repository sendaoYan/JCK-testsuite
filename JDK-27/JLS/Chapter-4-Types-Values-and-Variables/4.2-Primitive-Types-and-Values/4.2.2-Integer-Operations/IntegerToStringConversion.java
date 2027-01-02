/*
 * @test
 * @summary JLS 4.2.2: string concatenation converts a byte, short, int, or
 *          long operand to its decimal form and a char operand to its
 *          character.
 * @run main IntegerToStringConversion
 */

public class IntegerToStringConversion {
    public static void main(String[] args) {
        if (!("" + (byte) 1).equals("1")) throw new AssertionError("byte 1");
        if (!("" + (short) -2).equals("-2")) throw new AssertionError("short -2");
        if (!("" + 3L).equals("3")) throw new AssertionError("long 3");
        if (!("" + 'a').equals("a")) throw new AssertionError("char a");
        if (!("" + (int) 'a').equals("97")) throw new AssertionError("int 'a'");
        if (!("" + (byte) -128).equals("-128")) throw new AssertionError("byte -128");
        if (!("" + (short) 32767).equals("32767")) throw new AssertionError("short max");
        if (!("" + Long.MIN_VALUE).equals("-9223372036854775808")) {
            throw new AssertionError("long min");
        }
        if (!("" + '\u4e2d').equals("\u4e2d")) throw new AssertionError("non-ASCII char");
        System.out.println("PASS");
    }
}
