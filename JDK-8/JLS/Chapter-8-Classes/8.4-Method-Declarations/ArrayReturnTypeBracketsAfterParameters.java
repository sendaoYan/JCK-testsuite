/*
 * @test
 * @summary JLS 8.4 (Java SE 8): the declaration of a method that returns an
 *          array is allowed to place some or all of the bracket pairs that
 *          denote the array type after the formal parameter list.
 * @run main ArrayReturnTypeBracketsAfterParameters
 */
public class ArrayReturnTypeBracketsAfterParameters {
    int m()[] { return new int[] { 1, 2 }; }
    int[] n()[] { return new int[][] { { 3, 4 } }; }

    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        ArrayReturnTypeBracketsAfterParameters o = new ArrayReturnTypeBracketsAfterParameters();
        int[] a = o.m();
        check(a.length == 2 && a[1] == 2, "brackets after parameter list denote int[] return type");
        int[][] b = o.n();
        check(b.length == 1 && b[0][0] == 3, "mixed brackets denote int[][] return type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
