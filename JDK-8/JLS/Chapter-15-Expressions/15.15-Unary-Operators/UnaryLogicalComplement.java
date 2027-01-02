/*
 * @test
 * @summary JLS 15.15.6 (Java SE 8): the operand of ! must be boolean or
 *          Boolean; a Boolean operand is unboxed at run time (null throws
 *          NullPointerException) and the result is its logical negation.
 * @run main UnaryLogicalComplement
 */

public class UnaryLogicalComplement {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean not(Boolean b) { return !b; }

    public static void main(String[] args) {
        check(not(Boolean.TRUE) == false, "!Boolean.TRUE unboxes and yields false");
        check(not(Boolean.FALSE) == true, "!Boolean.FALSE unboxes and yields true");
        check(!false == true && !true == false, "! on primitive boolean");

        boolean npe = false;
        try {
            boolean b = !(Boolean) null;
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "!null Boolean unboxes and throws NullPointerException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
