/*
 * @test
 * @summary JLS 15.15.3 (Java SE 8): the operand of unary + must be convertible
 *          to a primitive numeric type; unary numeric promotion is performed
 *          and the type of the expression is the promoted type (byte, short,
 *          char and boxed Integer operands yield int), and the result is the
 *          promoted value.
 * @run main UnaryPlusPromotion
 */

public class UnaryPlusPromotion {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object plusByte(byte b) { return +b; }
    static Object plusShort(short s) { return +s; }
    static Object plusChar(char c) { return +c; }
    static int plusInteger(Integer i) { return +i; }

    public static void main(String[] args) {
        byte b = 1;
        int i = +b;
        check(i == 1, "int i = +b compiles and equals 1");
        Integer I = 1;
        int j = +I;
        check(j == 1, "Integer operand unboxes for unary plus");

        Object ob = plusByte((byte) 1);
        check(ob instanceof Integer && ((Integer) ob) == 1,
              "+byte has promoted type int");
        Object os = plusShort((short) 2);
        check(os instanceof Integer && ((Integer) os) == 2,
              "+short has promoted type int");
        Object oc = plusChar('a');
        check(oc instanceof Integer && ((Integer) oc) == 97,
              "+char has promoted type int and value 97");
        check(plusInteger(Integer.valueOf(-5)) == -5, "+Integer == -5");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
