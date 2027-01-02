/*
 * @test
 * @summary JLS 15.22.2 (Java SE 8): when both operands of &, ^, or | are of
 *          type boolean or Boolean, the expression has type boolean and
 *          Boolean operands are unboxed as necessary; unboxing null throws
 *          NullPointerException.
 * @run main BooleanLogicalUnboxing
 */

public class BooleanLogicalUnboxing {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Boolean T = Boolean.TRUE;
        Boolean F = Boolean.FALSE;
        check((T & true) == true, "Boolean.TRUE & true");
        check((T & F) == false, "Boolean.TRUE & Boolean.FALSE");
        check((F | T) == true, "Boolean.FALSE | Boolean.TRUE");
        check((T | false) == true, "Boolean.TRUE | false");
        check((T ^ T) == false, "Boolean.TRUE ^ Boolean.TRUE");
        check((T ^ F) == true, "Boolean.TRUE ^ Boolean.FALSE");
        check((T & false) == false, "Boolean.TRUE & false");

        boolean npeAnd = false;
        try {
            boolean b = true & (Boolean) null;
        } catch (NullPointerException e) {
            npeAnd = true;
        }
        check(npeAnd, "null Boolean & throws NullPointerException");

        boolean npeOr = false;
        try {
            boolean b = (Boolean) null | false;
        } catch (NullPointerException e) {
            npeOr = true;
        }
        check(npeOr, "null Boolean | throws NullPointerException");

        boolean npeXor = false;
        try {
            boolean b = (Boolean) null ^ true;
        } catch (NullPointerException e) {
            npeXor = true;
        }
        check(npeXor, "null Boolean ^ throws NullPointerException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
