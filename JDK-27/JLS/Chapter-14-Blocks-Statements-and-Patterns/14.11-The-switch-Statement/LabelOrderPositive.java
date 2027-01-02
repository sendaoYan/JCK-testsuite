/*
 * @test
 * @summary JLS 14.11.1: a default label may precede case labels without a null
 *          literal or patterns; multiple case labels without pattern variables
 *          may share a statement group.
 * @run main LabelOrderPositive
 */

public class LabelOrderPositive {
    record R() { }
    record S() { }

    static int defaultFirst(int i) {
        int r = 0;
        switch (i) {
            default -> r = -1;
            case 42 -> r = 42;
        }
        return r;
    }

    static int multiLabel(Object o) {
        switch (o) {
            case R():
            case S():
                return 7;
            default:
                return 0;
        }
    }

    public static void main(String[] args) {
        if (defaultFirst(42) != 42) throw new AssertionError("case 42");
        if (defaultFirst(1) != -1) throw new AssertionError("default");
        if (multiLabel(new R()) != 7) throw new AssertionError("R");
        if (multiLabel(new S()) != 7) throw new AssertionError("S");
        if (multiLabel("x") != 0) throw new AssertionError("default");
        System.out.println("PASS");
    }
}
