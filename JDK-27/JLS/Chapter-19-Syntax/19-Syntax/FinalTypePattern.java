/*
 * @test
 * @summary JLS 19 (TypePattern): a type pattern is a local variable
 *          declaration, so the variable modifier final is permitted before the
 *          pattern's type.
 * @run main FinalTypePattern
 */

public class FinalTypePattern {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int length(Object o) {
        if (o instanceof final String s) {
            return s.length();
        }
        return -1;
    }

    public static void main(String[] args) {
        check(length("hello") == 5, "final type pattern binds and matches");
        check(length(42) == -1, "final type pattern does not match non-String");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
