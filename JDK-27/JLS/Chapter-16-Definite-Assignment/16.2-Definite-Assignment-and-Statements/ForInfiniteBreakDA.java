/*
 * @test
 * @summary JLS 16.2.12: a for statement with no condition expression has no
 *          "condition false" completion; a variable assigned before every break
 *          that exits the for statement is definitely assigned after it.
 * @run main ForInfiniteBreakDA
 */

public class ForInfiniteBreakDA {
    static int pick() {
        int x;
        for (;;) {
            x = 1;
            break;
        }
        return x;
    }

    public static void main(String[] args) {
        if (pick() != 1) throw new AssertionError("pick()");
        System.out.println("PASS");
    }
}
