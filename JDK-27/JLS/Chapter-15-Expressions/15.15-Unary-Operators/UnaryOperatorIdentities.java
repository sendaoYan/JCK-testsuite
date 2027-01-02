/*
 * @test
 * @summary JLS 15.15.3/15.15.4/15.15.5: for every int or long x, -x equals
 *          ~x + 1; negating positive infinity yields negative infinity; and
 *          logical complement of a boxed Boolean unboxes and inverts.
 * @run main UnaryOperatorIdentities
 */

public class UnaryOperatorIdentities {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int neg(int x) { return -x; }
    static int comp(int x) { return ~x; }
    static long neg(long x) { return -x; }
    static double neg(double x) { return -x; }
    static long comp(long x) { return ~x; }
    static boolean not(Boolean b) { return !b; }

    public static void main(String[] args) {
        int[] ints = { 0, 1, -1, 42, Integer.MIN_VALUE, Integer.MAX_VALUE };
        for (int x : ints) {
            check(neg(x) == comp(x) + 1, "-x == ~x + 1 for int " + x);
        }
        long[] longs = { 0L, 1L, -1L, 42L, Long.MIN_VALUE, Long.MAX_VALUE };
        for (long x : longs) {
            check(neg(x) == comp(x) + 1, "-x == ~x + 1 for long " + x);
        }
        check(neg(Double.POSITIVE_INFINITY) == Double.NEGATIVE_INFINITY,
                "-Inf from negating +Inf");
        check(not(Boolean.TRUE) == false && not(Boolean.FALSE) == true,
                "!Boolean unboxes and inverts");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
