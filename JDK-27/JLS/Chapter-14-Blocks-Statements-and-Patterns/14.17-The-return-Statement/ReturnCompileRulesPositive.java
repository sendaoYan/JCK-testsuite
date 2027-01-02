/*
 * @test
 * @summary JLS 14.17: return with no value in a void method, return with a
 *          value in a non-void method, return in a lambda, return in a switch
 *          statement, return in a try with a normal finally, and return in a
 *          constructor epilogue are all legal.
 * @run main ReturnCompileRulesPositive
 */

public class ReturnCompileRulesPositive {
    void voidReturn() {
        return;
    }

    int intReturn() {
        return 1;
    }

    Runnable lambdaReturn() {
        return () -> { return; };
    }

    int switchStatementReturn(int x) {
        switch (x) {
            case 1: return 10;
            default: return 20;
        }
    }

    int tryFinallyReturn() {
        try {
            return 1;
        } finally {
            // finally completes normally; the pending return value is preserved
        }
    }

    ReturnCompileRulesPositive() {
        super();
        return;
    }

    public static void main(String[] args) {
        ReturnCompileRulesPositive t = new ReturnCompileRulesPositive();
        t.voidReturn();
        if (t.intReturn() != 1) throw new AssertionError("intReturn");
        if (t.switchStatementReturn(1) != 10) throw new AssertionError("switch 1");
        if (t.switchStatementReturn(2) != 20) throw new AssertionError("switch 2");
        if (t.tryFinallyReturn() != 1) throw new AssertionError("tryFinallyReturn");
        t.lambdaReturn().run();
        System.out.println("PASS");
    }
}
