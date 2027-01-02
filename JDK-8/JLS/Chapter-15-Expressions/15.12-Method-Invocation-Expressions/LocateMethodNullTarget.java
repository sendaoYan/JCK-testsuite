/*
 * @test
 * @summary JLS 15.12.4.4 (Java SE 8): when locating an instance method to
 *          invoke, if the target reference is null a NullPointerException is
 *          thrown at this point.
 * @run main LocateMethodNullTarget
 */

public class LocateMethodNullTarget {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class S {
        void m() { }
    }

    public static void main(String[] args) {
        S s = null;
        try {
            s.m();
            check(false, "invocation on null target unexpectedly succeeded");
        } catch (NullPointerException e) {
            passed++;
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
