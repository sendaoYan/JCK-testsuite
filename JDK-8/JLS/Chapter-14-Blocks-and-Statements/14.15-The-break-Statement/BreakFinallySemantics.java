/*
 * @test
 * @summary JLS 14.15 (Java SE 8): finally clauses of try statements within the
 *          break target execute, innermost to outermost, before control is
 *          transferred to the break target; abrupt completion of a finally
 *          clause disrupts the transfer initiated by the break.
 * @run main BreakFinallySemantics
 */

public class BreakFinallySemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        StringBuilder log = new StringBuilder();
        boolean after = false;
        l: {
            try {
                break l;
            } finally {
                log.append('F');
            }
        }
        after = true;
        check("F".equals(log.toString()), "finally runs before break transfers control");
        check(after, "execution continues after the labeled statement");

        // Nested finally clauses run innermost to outermost.
        log.setLength(0);
        l2: {
            try {
                try {
                    break l2;
                } finally {
                    log.append('i');
                }
            } finally {
                log.append('o');
            }
        }
        check("io".equals(log.toString()), "nested finally clauses run innermost to outermost");

        // Abrupt completion of finally discards the break.
        boolean caught = false;
        try {
            l3: {
                try {
                    break l3;
                } finally {
                    throw new RuntimeException("finally");
                }
            }
        } catch (RuntimeException e) {
            caught = "finally".equals(e.getMessage());
        }
        check(caught, "abrupt finally discards break and propagates");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
