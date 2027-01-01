/*
 * @test
 * @summary JLS 7.6 (Java SE 8): extra ";" tokens at the level of type
 *          declarations have no effect on the meaning of the compilation unit.
 * @run main StraySemicolons
 */

public class StraySemicolons {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Stray ";" tokens at the type-declaration level are legal and have no
        // effect on the compilation unit: both top-level types still exist and
        // are independently instantiable.
        StraySemicolons a = new StraySemicolons();
        AlsoHere b = new AlsoHere();
        Class<?> ca = a.getClass();
        Class<?> cb = b.getClass();
        check(ca != cb, "two distinct top-level types declared");
        check("StraySemicolons".equals(ca.getSimpleName()), "primary top-level type named StraySemicolons");
        check("AlsoHere".equals(cb.getSimpleName()), "secondary top-level type named AlsoHere");
        System.out.println("PASS (" + passed + " assertions)");
    }
}

;   // stray semicolon

class AlsoHere {}

;
