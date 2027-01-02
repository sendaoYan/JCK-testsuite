/*
 * @test
 * @summary JLS 16.1.6: when the switch block consists of switch labeled
 *          statement groups, a variable is definitely assigned after a switch
 *          expression iff it is definitely assigned after every yield
 *          expression that may exit the switch expression; assigning it in
 *          every group makes it definitely assigned.
 * @run main SwitchExpressionLabeledGroupDA
 */

public class SwitchExpressionLabeledGroupDA {
    static int pick(int sel) {
        int x;
        int r = switch (sel) {
            case 1:
                x = 10;
                yield 1;
            default:
                x = 20;
                yield 2;
        };
        return x + r;
    }

    public static void main(String[] args) {
        if (pick(1) != 11) throw new AssertionError("pick(1)");
        if (pick(2) != 22) throw new AssertionError("pick(2)");
        System.out.println("PASS");
    }
}
