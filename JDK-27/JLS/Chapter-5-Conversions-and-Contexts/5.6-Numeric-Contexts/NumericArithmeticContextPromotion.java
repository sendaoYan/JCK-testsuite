/*
 * @test
 * @summary JLS 5.6: numeric arithmetic contexts include unary +/-, /, %,
 *          comparisons, ==, bitwise | and ^, and >>>; each byte/short/char
 *          operand is promoted to int. Numeric array contexts promote the
 *          index expression to int as well.
 * @run main NumericArithmeticContextPromotion
 */

public class NumericArithmeticContextPromotion {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int plus(byte b) { return +b; }
    static int minus(char c) { return -c; }
    static int divide(short a, byte b) { return a / b; }
    static int mod(char a, int b) { return a % b; }
    static boolean less(byte a, char b) { return a < b; }
    static boolean equal(byte a, short b) { return a == b; }
    static int or(byte a, char b) { return a | b; }
    static int xor(short a, byte b) { return a ^ b; }
    static int unsignedShift(byte a) { return a >>> 1; }
    static int index(char c, int[] a) { return a[c]; }

    public static void main(String[] args) {
        check(plus((byte) 5) == 5, "unary + promotes byte to int");
        check(minus('A') == -65, "unary - promotes char to int");
        check(divide((short) 7, (byte) 2) == 3, "/ promotes short and byte to int");
        check(mod('A', 10) == 5, "% promotes char to int");
        check(less((byte) 1, 'A'), "< promotes byte and char to int");
        check(equal((byte) 5, (short) 5), "== promotes byte and short to int");
        check(or((byte) 0x0f, 'A') == (0x0f | 65), "| promotes to int");
        check(xor((short) 0x0f, (byte) 0x03) == (0x0f ^ 0x03), "^ promotes to int");
        check(unsignedShift((byte) -1) == 0x7fffffff, ">>> promotes byte to int before shifting");

        int[] a = new int[70];
        a[65] = 80;
        check(index('A', a) == 80, "char array index promoted to int");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
