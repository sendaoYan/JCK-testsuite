/*
 * @test
 * @summary JLS 15.26.2 (Java SE 8): E1 op= E2 is equivalent to
 *          E1 = (T)((E1) op (E2)) except that E1 is evaluated only once; the
 *          left-hand value is saved before the right-hand operand is
 *          evaluated; for an array component the reference and index are
 *          checked before the right-hand operand is evaluated (Examples
 *          15.26.2-1 and 15.26.2-2).
 * @run main CompoundAssignmentEvaluation
 */

public class CompoundAssignmentEvaluation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int thrower() {
        throw new IllegalStateException("rhs");
    }

    static class Counter {
        int value = 10;
        int inc() { return value + 1; }
    }

    public static void main(String[] args) {
        short x = 3;
        x += 4.6;
        check(x == 7, "short += double narrows (short)(3 + 4.6) == 7, got " + x);

        int i = 0;
        int[] a = {5, 6};
        a[i++] += 1;
        check(i == 1, "left-hand index expression evaluated exactly once");
        check(a[0] == 6, "a[0] incremented");
        check(a[1] == 6, "a[1] unchanged");

        // Example 15.26.2-2: saved left-hand value
        int k = 1;
        int[] arr = {1};
        k += (k = 4) * (k + 2);
        arr[0] += (arr[0] = 4) * (arr[0] + 2);
        check(k == 25, "k += (k = 4) * (k + 2) must be 25, got " + k);
        check(arr[0] == 25, "arr[0] += (arr[0] = 4) * (arr[0] + 2) must be 25, got " + arr[0]);

        // The remembered left-hand variable is the original one
        Counter first = new Counter();
        Counter[] slot = { first };
        slot[0].value += (slot[0] = new Counter()).inc();
        check(first.value == 21, "saved left-hand variable is the original Counter, got " + first.value);
        check(slot[0].value == 10, "new Counter untouched, got " + slot[0].value);

        // null array reference is checked before the right-hand operand is evaluated
        int[] nullArr = null;
        boolean caughtNpe = false;
        try {
            nullArr[0] += 1 / 0;
        } catch (NullPointerException e) {
            caughtNpe = true;
        } catch (ArithmeticException e) {
            check(false, "ArithmeticException must not precede the null check");
        }
        check(caughtNpe, "NullPointerException precedes evaluation of the right-hand operand");

        // out-of-bounds index is checked before the right-hand operand is evaluated
        int[] small = new int[1];
        boolean caughtAioobe = false;
        try {
            small[5] += 1 / 0;
        } catch (ArrayIndexOutOfBoundsException e) {
            caughtAioobe = true;
        } catch (ArithmeticException e) {
            check(false, "ArithmeticException must not precede the bounds check");
        }
        check(caughtAioobe, "ArrayIndexOutOfBoundsException precedes evaluation of the right-hand operand");

        // abrupt right-hand operand: no assignment occurs
        int v = 5;
        try {
            v += (v = 9) + thrower();
            check(false, "right-hand operand unexpectedly completed");
        } catch (IllegalStateException e) {
            check("rhs".equals(e.getMessage()), "right-hand exception propagates");
        }
        check(v == 9, "compound assignment did not store; inner assignment stands, got " + v);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
