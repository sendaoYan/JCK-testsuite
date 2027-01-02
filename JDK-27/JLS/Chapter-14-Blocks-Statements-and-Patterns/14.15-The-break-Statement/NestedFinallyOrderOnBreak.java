/*
 * @test
 * @summary JLS 14.15: when a labeled break exits nested try statements, their
 *          finally clauses are executed in order from innermost to outermost
 *          before control is transferred to the break target.
 * @run main NestedFinallyOrderOnBreak
 */

public class NestedFinallyOrderOnBreak {
    static StringBuilder log = new StringBuilder();

    public static void main(String[] args) {
        outer:
        for (;;) {
            try {
                try {
                    log.append("break");
                    break outer;
                } finally {
                    log.append("inner");
                }
            } finally {
                log.append("outer");
            }
        }
        if (!"breakinnerouter".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
