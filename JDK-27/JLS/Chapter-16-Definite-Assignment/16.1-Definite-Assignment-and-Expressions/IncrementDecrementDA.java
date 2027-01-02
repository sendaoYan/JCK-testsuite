/*
 * @test
 * @summary JLS 15.14.2 / 15.14.3 / 15.15.1 / 15.15.2: postfix and prefix
 *          increment/decrement return the old or new value while updating the
 *          variable (the definite-assignment rule for ++/-- is JLS 16.1.9 and
 *          is covered by IncrementDecrementUnassignedFail).
 * @run main IncrementDecrementDA
 */

public class IncrementDecrementDA {
    public static void main(String[] args) {
        int x = 0;
        x++;
        if (x != 1) throw new AssertionError("x++");
        ++x;
        if (x != 2) throw new AssertionError("++x");

        int y = x--;   // y == 2, then x == 1
        if (y != 2 || x != 1) throw new AssertionError("x--");

        int z = --x;   // z == 0, then x == 0
        if (z != 0 || x != 0) throw new AssertionError("--x");

        System.out.println("PASS");
    }
}
