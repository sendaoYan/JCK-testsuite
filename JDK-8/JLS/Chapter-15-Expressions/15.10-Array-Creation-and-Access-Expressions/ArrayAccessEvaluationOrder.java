/*
 * @test
 * @summary JLS 15.10.4 (Java SE 8): the array reference expression is
 *          evaluated first, then the index expression; an abrupt array
 *          reference means the index is not evaluated; a null array
 *          reference throws NullPointerException only after the index
 *          expression has completed normally; out-of-range indices throw
 *          ArrayIndexOutOfBoundsException (Examples 15.10.4-1/-2/-3).
 * @run main ArrayAccessEvaluationOrder
 */

public class ArrayAccessEvaluationOrder {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int[] skedaddle() throws Exception {
        throw new Exception("Ciao");
    }

    static int[] nada() {
        return null;
    }

    static int vamoose() throws Exception {
        throw new Exception("Twenty-three skidoo!");
    }

    public static void main(String[] args) {
        // Example 15.10.4-1: array reference is evaluated first
        int[] a = {11, 12, 13, 14};
        int[] b = {0, 1, 2, 3};
        check(a[(a = b)[3]] == 14, "array reference a is evaluated before the index expression");
        check(a == b, "assignment in the index expression took effect");

        // Example 15.10.4-2: abrupt array reference evaluation
        int index = 1;
        try {
            skedaddle()[index = 2]++;
            check(false, "skedaddle unexpectedly returned");
        } catch (Exception e) {
            check("Ciao".equals(e.getMessage()), "abrupt array reference propagates: " + e);
        }
        check(index == 1, "index expression is not evaluated when the array reference completes abruptly");

        // Example 15.10.4-3: null array reference
        index = 1;
        try {
            nada()[index = 2]++;
            check(false, "nada unexpectedly returned");
        } catch (NullPointerException e) {
            check(index == 2, "index expression evaluated before the null check");
        }
        check(index == 2, "index assignment occurred before NullPointerException");

        // Index expression must complete before the null check
        int[] n = null;
        try {
            int i = n[vamoose()];
            check(i == 0, "vamoose unexpectedly returned");
        } catch (NullPointerException e) {
            check(false, "NullPointerException must not occur before the index expression is evaluated");
        } catch (Exception e) {
            check("Twenty-three skidoo!".equals(e.getMessage()), "index exception propagates: " + e);
        }

        // ArrayIndexOutOfBoundsException
        int[] small = {1, 2};
        boolean caught = false;
        try {
            int v = small[2];
            check(v == 0, "out-of-bounds access unexpectedly produced a value");
        } catch (ArrayIndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "index == length throws ArrayIndexOutOfBoundsException");
        caught = false;
        try {
            small[-1] = 5;
        } catch (ArrayIndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "negative index throws ArrayIndexOutOfBoundsException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
