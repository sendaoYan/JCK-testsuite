/*
 * @test
 * @summary JLS 15.26 (Java SE 8): assignment operators are syntactically
 *          right-associative, so a = b = c means a = (b = c); the result of an
 *          assignment expression is the value of the variable after the
 *          assignment.
 * @run main AssignmentRightAssociative
 */

public class AssignmentRightAssociative {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int a, b, c;
        a = b = c = 5;
        check(a == 5 && b == 5 && c == 5, "a = b = c = 5 assigns all three");

        int value = (a = b = 10);
        check(value == 10 && a == 10 && b == 10,
              "the value of an assignment expression is the assigned value");

        int d = 1, e = 0;
        d = e = d + 1;
        check(d == 2 && e == 2, "right-hand side evaluated before assignment to d");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
