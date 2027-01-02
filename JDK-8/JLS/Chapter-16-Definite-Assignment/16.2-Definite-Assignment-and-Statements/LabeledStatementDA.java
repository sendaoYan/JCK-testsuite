/*
 * @test
 * @summary JLS 16.2.5 (Java SE 8): V is definitely assigned after a labeled
 *          statement L : S iff V is definitely assigned after S and before
 *          every break statement that may exit L : S.
 * @run main LabeledStatementDA
 */

public class LabeledStatementDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int run(boolean c) {
        int x;
        l: {
            x = 1;
            if (c) break l;
            x = 2;
        }
        return x;
    }

    static int simple() {
        int x;
        l: {
            x = 1;
            break l;
        }
        return x;
    }

    public static void main(String[] args) {
        check(run(true) == 1, "break after x = 1 exits the labeled block");
        check(run(false) == 2, "normal completion of the labeled block");
        check(simple() == 1, "unconditional break after assignment");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
