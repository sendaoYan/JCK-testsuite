/*
 * @test
 * @summary JLS 16.2.5: a variable assigned before every break that exits a
 *          labeled statement and after its body is definitely assigned after
 *          the labeled statement, so it may be read afterward.
 * @run main LabeledBreakAssignedDA
 */

public class LabeledBreakAssignedDA {
    static int pick(boolean b) {
        int x;
        L: {
            x = 1;
            if (b) break L;
            x = 2;
        }
        return x;
    }

    public static void main(String[] args) {
        if (pick(true) != 1) throw new AssertionError("pick(true)");
        if (pick(false) != 2) throw new AssertionError("pick(false)");
        System.out.println("PASS");
    }
}
