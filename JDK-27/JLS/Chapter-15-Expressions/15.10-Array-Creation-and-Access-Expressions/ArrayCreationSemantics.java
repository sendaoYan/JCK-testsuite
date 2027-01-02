/*
 * @test
 * @summary JLS 15.10.1/15.10.2: dimension expressions undergo unary numeric
 *          promotion (char 'a' gives 97) and are evaluated left-to-right with
 *          abrupt completion stopping the right ones; the type of an array
 *          creation expression removes new and dimension expressions
 *          (new double[3][3][] has type double[][][]); array initializers may
 *          be indexed directly; and array components of a final array
 *          variable are still assignable.
 * @run main ArrayCreationSemantics
 */

public class ArrayCreationSemantics {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int side;
    static int side() { side++; return 1; }
    static int boom() { throw new IllegalStateException("boom"); }

    public static void main(String[] args) {
        check(new int['a'].length == 97, "new int['a'] has length 97");

        check(new int[] { 5 }[0] == 5, "new int[]{5}[0] == 5");

        final int[] a = { 0 };
        a[0] = 1;
        check(a[0] == 1, "components of a final array variable are not final");

        Object o = new double[3][3][];
        check(o.getClass().getName().equals("[[[D"),
                "new double[3][3][] has runtime class [[[D");
        double[][][] d = new double[3][3][];
        check(d.length == 3 && d[0].length == 3, "double[][][] type and shape");

        int i = 4;
        int[][] ia = new int[i][i = 3];
        check(ia.length == 4 && ia[0].length == 3,
                "dimension expressions evaluated left-to-right (Example 15.10.2-1)");

        side = 0;
        try {
            int[][] x = new int[boom()][side()];
            throw new AssertionError("expected exception");
        } catch (IllegalStateException e) {
            check(side == 0, "abrupt dimension expression skips right ones");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
