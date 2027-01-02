/*
 * @test
 * @summary JLS 15.21.2 (Java SE 8): when one operand of == / != is boolean and
 *          the other is Boolean, the Boolean is unboxed and boolean equality
 *          is performed; unboxing null throws NullPointerException; for boolean
 *          operands != behaves the same as ^.
 * @run main BooleanEqualityUnboxing
 */

public class BooleanEqualityUnboxing {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Boolean T = Boolean.TRUE;
        Boolean F = Boolean.FALSE;
        check(T == true, "Boolean.TRUE == true unboxes");
        check(T != false, "Boolean.TRUE != false unboxes");
        check(F == false, "Boolean.FALSE == false unboxes");
        check(F != true, "Boolean.FALSE != true unboxes");
        check((T != true) == (T ^ true), "(B != true) == (B ^ true) for B=true");
        check((F != true) == (F ^ true), "(B != true) == (B ^ true) for B=false");
        check((T != false) == (T ^ false), "(B != false) == (B ^ false) for B=true");
        check((F != false) == (F ^ false), "(B != false) == (B ^ false) for B=false");

        boolean npeEq = false;
        try {
            boolean z = (Boolean) null == true;
        } catch (NullPointerException e) {
            npeEq = true;
        }
        check(npeEq, "null Boolean == true unboxes and throws NullPointerException");

        boolean npeNe = false;
        try {
            boolean z = (Boolean) null != false;
        } catch (NullPointerException e) {
            npeNe = true;
        }
        check(npeNe, "null Boolean != false unboxes and throws NullPointerException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
