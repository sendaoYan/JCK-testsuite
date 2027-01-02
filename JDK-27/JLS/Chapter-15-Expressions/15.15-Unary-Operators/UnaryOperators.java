/*
 * @test
 * @summary JLS 15.15: unary plus, unary minus, bitwise complement and logical
 *          complement; unary numeric promotion of byte/short/char yields int,
 *          unary minus on the minimum value wraps around, -(-0.0) is +0.0, and
 *          logical complement unboxes Boolean.
 * @run main UnaryOperators
 */

public class UnaryOperators {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Parameters prevent constant folding and pin the promoted operand type.
    static Object plus(byte v) { return +v; }
    static Object plus(short v) { return +v; }
    static Object plus(char v) { return +v; }
    static Object complement(byte v) { return ~v; }
    static Object complement(short v) { return ~v; }
    static Object complement(char v) { return ~v; }
    static int minus(int v) { return -v; }
    static long minus(long v) { return -v; }
    static float minus(float v) { return -v; }
    static double minus(double v) { return -v; }
    static boolean not(boolean b) { return !b; }

    public static void main(String[] args) {
        // JLS 15.15.3: unary plus applies unary numeric promotion, so byte,
        // short and char operands produce an int.
        check(plus((byte) 1) instanceof Integer, "+ of byte has type int (boxed Integer)");
        check(plus((short) 2) instanceof Integer, "+ of short has type int (boxed Integer)");
        check(plus('a') instanceof Integer, "+ of char has type int (boxed Integer)");
        check(((Integer) plus('a')) == 97, "+'a' == 97");
        check(((Integer) plus((byte) 1)) == 1, "+(byte)1 == 1");

        // JLS 15.15.4: unary minus; minimum value wraps around; -0.0 handling.
        check(minus(5) == -5, "unary minus of int");
        check(minus(Integer.MIN_VALUE) == Integer.MIN_VALUE, "unary minus of Integer.MIN_VALUE wraps");
        check(minus(Long.MIN_VALUE) == Long.MIN_VALUE, "unary minus of Long.MIN_VALUE wraps");
        check(minus(5.0) == -5.0, "unary minus of double");
        check(minus(5.0f) == -5.0f, "unary minus of float");
        check(Double.doubleToRawLongBits(minus(-0.0)) == 0L, "-(-0.0) is +0.0");
        check(Double.doubleToRawLongBits(minus(0.0)) == 0x8000000000000000L, "-(0.0) is -0.0");
        check(Double.isNaN(minus(Double.NaN)), "-NaN is NaN");
        check(Float.isNaN(minus(Float.NaN)), "-Float.NaN is NaN");

        // JLS 15.15.5: bitwise complement applies unary numeric promotion, so
        // byte, short and char operands produce an int.
        check(~0 == -1, "~0 == -1");
        check(~5 == -6, "~5 == -6");
        check(complement('a') instanceof Integer, "~ of char has type int");
        check(((Integer) complement('a')) == -98, "~'a' == -98");
        check(((Integer) complement((byte) 0)) == -1, "~(byte)0 == -1 as int");
        check(((Integer) complement((short) 5)) == -6, "~(short)5 == -6 as int");

        // JLS 15.15.6: logical complement applies unary boolean promotion
        // (unboxing) to a Boolean operand.
        check(not(Boolean.TRUE) == false, "!Boolean.TRUE unboxes and complements");
        check(not(Boolean.FALSE) == true, "!Boolean.FALSE unboxes and complements");
        check(!!true == true, "double logical complement");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
