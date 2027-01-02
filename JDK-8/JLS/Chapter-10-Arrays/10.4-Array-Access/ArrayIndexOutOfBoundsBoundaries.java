/*
 * @test
 * @summary JLS 10.4 (Java SE 8): an attempt to use an index less than zero or
 *          greater than or equal to the length of the array causes an
 *          ArrayIndexOutOfBoundsException; Example 10.4-1 sums 0..100 to 5050.
 * @run main ArrayIndexOutOfBoundsBoundaries
 */

public class ArrayIndexOutOfBoundsBoundaries {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run(); }

    static void expectAIOOBE(String label, Throwing r) {
        try {
            r.run();
        } catch (ArrayIndexOutOfBoundsException expected) {
            check(true, label + " throws ArrayIndexOutOfBoundsException");
            return;
        } catch (Throwable x) {
            throw new AssertionError(label + ": expected ArrayIndexOutOfBoundsException, got " + x);
        }
        throw new AssertionError(label + ": expected ArrayIndexOutOfBoundsException");
    }

    public static void main(String[] args) {
        final int[] a = new int[3];
        expectAIOOBE("a[-1] read", () -> { int x = a[-1]; });
        expectAIOOBE("a[a.length] read", () -> { int x = a[a.length]; });
        expectAIOOBE("a[-1] write", () -> { a[-1] = 1; });
        expectAIOOBE("a[a.length] write", () -> { a[a.length] = 1; });

        // Example 10.4-1.
        int[] ia = new int[101];
        for (int i = 0; i < ia.length; i++) ia[i] = i;
        int sum = 0;
        for (int e : ia) sum += e;
        check(sum == 5050, "Example 10.4-1 sum is 5050: " + sum);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
