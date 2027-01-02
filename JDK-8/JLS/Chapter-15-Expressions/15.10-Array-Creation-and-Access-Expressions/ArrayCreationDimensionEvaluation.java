/*
 * @test
 * @summary JLS 15.10.2 (Java SE 8): dimension expressions of an array
 *          creation expression are evaluated left-to-right; if one completes
 *          abruptly, expressions to its right are not evaluated; an
 *          OutOfMemoryError is thrown only after all dimension expressions
 *          have been evaluated.
 * @run main ArrayCreationDimensionEvaluation
 */

public class ArrayCreationDimensionEvaluation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int i = 99;
    static boolean marked;

    static int fail() throws Exception { throw new Exception("unimplemented"); }

    static int mark() {
        marked = true;
        return Integer.MAX_VALUE;
    }

    public static void main(String[] args) {
        // Abrupt dimension expression stops evaluation of later dimensions.
        try {
            int[][] a = new int[fail()][i = 1];
            check(false, "creation unexpectedly yielded " + a);
        } catch (Exception e) {
            check("unimplemented".equals(e.getMessage()), "abrupt dimension propagates");
        }
        check(i == 99, "later dimension expression not evaluated: i=" + i);

        // Example 15.10.2-1: each dimension fully evaluated left to right.
        i = 4;
        int[][] ia = new int[i][i = 3];
        check(ia.length == 4, "first dimension evaluated before second assignment");
        check(ia[0].length == 3, "second dimension sees assigned value 3");

        // Example 15.10.2-1 (Test2): abrupt index stops the later index assignment.
        int[][] a = { { 0, 1 }, { 10, 11 } };
        i = 99;
        try {
            a[fail()][i = 1]++;
            check(false, "array access unexpectedly succeeded");
        } catch (Exception e) {
            check("unimplemented".equals(e.getMessage()), "abrupt index propagates");
        }
        check(i == 99, "index expression to the right not evaluated: i=" + i);

        // Allocation happens after all dimensions are evaluated.
        try {
            long[][] big = new long[Integer.MAX_VALUE][mark()];
            check(false, "huge allocation unexpectedly yielded " + big);
        } catch (OutOfMemoryError expected) {
            passed++;
        }
        check(marked, "second dimension evaluated before OutOfMemoryError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
