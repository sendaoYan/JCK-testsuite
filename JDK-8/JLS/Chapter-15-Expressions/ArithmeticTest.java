/*
 * @test
 * @summary JLS 15.17-15.19 (Java SE 8): multiplicative, additive, shift, and
 *          bitwise operators, including integer overflow wrap-around. Operands
 *          are passed through method parameters so javac cannot constant-fold
 *          the operations away (JLS 15.28).
 * @run main ArithmeticTest
 */

public class ArithmeticTest {
    static int add(int a, int b)  { return a + b; }
    static int sub(int a, int b)  { return a - b; }
    static int mul(int a, int b)  { return a * b; }
    static int div(int a, int b)  { return a / b; }
    static int rem(int a, int b)  { return a % b; }
    static int shl(int a, int b)  { return a << b; }
    static int shr(int a, int b)  { return a >> b; }
    static int ushr(int a, int b) { return a >>> b; }
    static int and(int a, int b)  { return a & b; }
    static int or(int a, int b)   { return a | b; }
    static int xor(int a, int b)  { return a ^ b; }

    public static void main(String[] args) {
        if (div(7, 2) != 3 || rem(7, 2) != 1) throw new AssertionError("integer division/modulo");
        if (div(-7, 2) != -3 || rem(-7, 2) != -1) throw new AssertionError("truncation toward zero");
        if (add(mul(2, 3), 4) != 10) throw new AssertionError("precedence");
        if (add(Integer.MAX_VALUE, 1) != Integer.MIN_VALUE) throw new AssertionError("int overflow wrap");
        if (sub(Integer.MIN_VALUE, 1) != Integer.MAX_VALUE) throw new AssertionError("int underflow wrap");

        if (shl(1, 4) != 16) throw new AssertionError("left shift");
        if (shr(16, 2) != 4) throw new AssertionError("right shift");
        if (shr(-16, 2) != -4) throw new AssertionError("signed right shift");
        if (ushr(-1, 28) != 0x0F) throw new AssertionError("unsigned right shift");

        if (and(5, 3) != 1 || or(5, 3) != 7 || xor(5, 3) != 6) throw new AssertionError("bitwise");

        System.out.println("PASS");
    }
}
