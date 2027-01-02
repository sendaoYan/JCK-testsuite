/*
 * @test
 * @summary JLS 15.10.4, 15.26.1, 15.26.2: the array reference expression of
 *          an array access is evaluated before the index expression; if the
 *          reference evaluation completes abruptly the index is not evaluated
 *          (Example 15.10.4-2); a null reference throws NullPointerException
 *          only after the index expression has been evaluated (Example
 *          15.10.4-3); and for array-component assignments the evaluation
 *          order of the right-hand side relative to the null/bounds checks
 *          differs between simple and compound assignment.
 * @run main ArrayAccessEvaluationOrder
 */

public class ArrayAccessEvaluationOrder {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int side;
    static int side() { side++; return 1; }

    static int[] skedaddle() throws Exception {
        throw new Exception("Ciao");
    }
    static int[] nada() { return null; }

    public static void main(String[] args) throws Exception {
        // Example 15.10.4-1: array reference is evaluated first
        int[] a = { 11, 12, 13, 14 };
        int[] b = { 0, 1, 2, 3 };
        check(a[(a = b)[3]] == 14, "a[(a=b)[3]] == 14");

        // Example 15.10.4-2: abrupt array reference evaluation skips the index
        int index = 1;
        try {
            skedaddle()[index = 2]++;
            throw new AssertionError("expected exception");
        } catch (Exception e) {
            check(index == 1, "index assignment skipped when array ref throws");
        }

        // Example 15.10.4-3: null array reference checked after index evaluation
        index = 1;
        try {
            nada()[index = 2]++;
            throw new AssertionError("expected NPE");
        } catch (NullPointerException e) {
            check(index == 2, "index evaluated before null check");
        }

        // Simple assignment: RHS is evaluated before null/bounds checks
        int[] nullArr = null;
        side = 0;
        try {
            nullArr[side()] = side();
            throw new AssertionError("expected NPE");
        } catch (NullPointerException e) {
            check(side == 2, "simple assign evaluates index and RHS before null check");
        }

        int[] small = new int[1];
        side = 0;
        try {
            small[9] = side();
            throw new AssertionError("expected AIOOBE");
        } catch (ArrayIndexOutOfBoundsException e) {
            check(side == 1, "simple assign evaluates RHS before bounds check");
        }

        // Compound assignment: null/bounds checks happen before RHS evaluation
        side = 0;
        try {
            small[9] += side();
            throw new AssertionError("expected AIOOBE");
        } catch (ArrayIndexOutOfBoundsException e) {
            check(side == 0, "compound assign checks bounds before evaluating RHS");
        }

        side = 0;
        try {
            nullArr[0] += side();
            throw new AssertionError("expected NPE");
        } catch (NullPointerException e) {
            check(side == 0, "compound assign checks null before evaluating RHS");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
