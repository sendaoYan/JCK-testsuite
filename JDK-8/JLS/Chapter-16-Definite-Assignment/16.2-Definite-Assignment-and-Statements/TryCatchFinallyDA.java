/*
 * @test
 * @summary JLS 16.2.15 (Java SE 8): a variable assigned in the try block and in
 *          every catch block is definitely assigned after a try statement; with
 *          a finally block, a variable definitely assigned after the finally
 *          block is definitely assigned after the try statement.
 * @run main TryCatchFinallyDA
 */

public class TryCatchFinallyDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int[] finallyRan = { 0 };
        int x;
        try { x = 1; } catch (RuntimeException e) { x = 2; }
        finally { finallyRan[0]++; }
        check(x == 1, "x assigned in try and catch");
        check(finallyRan[0] == 1, "finally block runs once");

        int y;
        try { throw new IllegalStateException(); }
        catch (IllegalStateException e) { y = 2; }
        finally { finallyRan[0]++; }
        check(y == 2, "y assigned in catch");
        check(finallyRan[0] == 2, "finally block runs after catch");

        // JLS 16.2.15: with a finally block, V is definitely assigned after the
        // try statement if V is definitely assigned after the finally block.
        int z;
        try { } finally { z = 1; }
        check(z == 1, "z assigned in finally");
        int w = z;   // compiles only because z is definitely assigned after try
        check(w == 1, "z definitely assigned after try-finally");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
