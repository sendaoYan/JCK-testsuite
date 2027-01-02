/*
 * @test
 * @summary JLS 15.22: integer bitwise operators apply binary numeric
 *          promotion (byte & byte has type int), boolean & ^ | operate on
 *          booleans and unbox Boolean operands, & has higher precedence than
 *          ^ which has higher precedence than |, and && accepts Boolean by
 *          unboxing.
 * @run main BitwiseLogicalSemantics
 */

public class BitwiseLogicalSemantics {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object and(byte a, byte b) { return a & b; }

    public static void main(String[] args) {
        Object o = and((byte) 1, (byte) 3);
        check(o instanceof Integer && ((Integer) o) == 1,
                "byte & byte undergoes binary numeric promotion to int");

        check((false ^ true) == true, "false ^ true == true");
        check((Boolean.TRUE & false) == false, "Boolean.TRUE & false unboxes");
        check((Boolean.FALSE | true) == true, "Boolean.FALSE | true unboxes");

        // & > ^ > |: true | true ^ true is true | (true ^ true) == true
        boolean b = true | true ^ true;
        check(b == (true | (true ^ true)), "precedence & > ^ > |");
        boolean c = true ^ true & false;
        check(c == (true ^ (true & false)), "precedence & before ^");

        check((Boolean.TRUE && true) == true, "Boolean && boolean unboxes");
        check((Boolean.FALSE || false) == false, "Boolean || boolean unboxes");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
