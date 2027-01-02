/*
 * @test
 * @summary JLS 15.12.2 (Java SE 8): Example 15.12.2-1 - within the subclass,
 *          two(3) selects the accessible two(long) declared in the subclass
 *          even though the superclass has an applicable (inaccessible)
 *          private two(int).
 * @run main OverloadAccessibleSelection
 */

public class OverloadAccessibleSelection {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Doubler {
        static int two() { return two(1); }
        private static int two(int i) { return 2 * i; }
    }

    static class Test extends Doubler {
        static long two(long j) { return j + j; }
    }

    public static void main(String[] args) {
        check(Doubler.two() == 2, "Doubler.two() calls its private two(int) internally");
        check(Test.two(3) == 6L, "Test.two(3) widens 3 to long and calls Test.two(long)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
