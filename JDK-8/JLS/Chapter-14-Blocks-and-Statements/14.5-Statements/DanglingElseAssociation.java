/*
 * @test
 * @summary JLS 14.5 / 14.9.2 (Java SE 8): the grammar uses StatementNoShortIf
 *          so an else clause belongs to the innermost if statement that can
 *          own it; braces change the association.
 * @run main DanglingElseAssociation
 */

public class DanglingElseAssociation {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        int x = 0;
        boolean a = true, b = false;
        if (a)
            if (b)
                x = 1;
            else
                x = 2;
        check(x == 2, "else belongs to the inner if: x=" + x);

        x = 0;
        if (a) {
            if (b)
                x = 1;
        } else {
            x = 3;
        }
        check(x == 0, "braces attach else to outer if; outer condition true so else not run: x=" + x);

        x = 0;
        a = true;
        b = true;
        if (a)
            if (b)
                x = 1;
            else
                x = 2;
        check(x == 1, "inner then-branch runs when b is true: x=" + x);

        x = 0;
        a = false;
        b = false;
        if (a)
            if (b)
                x = 1;
            else
                x = 2;
        check(x == 0, "outer condition false skips inner if and its else: x=" + x);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
