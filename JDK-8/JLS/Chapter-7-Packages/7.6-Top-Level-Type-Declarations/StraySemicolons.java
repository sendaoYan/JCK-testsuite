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
        check(new StraySemicolons() != null, "primary top-level type instantiable");
        check(new AlsoHere() != null, "secondary top-level type instantiable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}

;   // stray semicolon

class AlsoHere {}

;
