/*
 * @test
 * @summary JLS 5.6: the second and third operands of a numeric conditional
 *          expression occur in a numeric choice context. When one operand is
 *          byte/short/char and the other is a constant int representable in
 *          that type, the promoted type is byte/short/char respectively.
 * @run main NumericConditionalPromotion
 */

public class NumericConditionalPromotion {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte chooseByte(boolean c, byte b) { return c ? b : (byte) 2; }
    static short chooseShort(boolean c) { return c ? (short) 1 : 2; }
    static char chooseChar(boolean c) { return c ? (char) 65 : 66; }

    public static void main(String[] args) {
        byte b = 1;
        byte rb = chooseByte(true, b);
        check(rb == 1, "numeric choice context promotes to byte");
        check(chooseByte(false, b) == 2, "byte branch constant narrowed to byte");
        check(chooseShort(true) == 1 && chooseShort(false) == 2, "numeric choice context promotes to short");
        check(chooseChar(true) == 65 && chooseChar(false) == 66, "numeric choice context promotes to char");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
