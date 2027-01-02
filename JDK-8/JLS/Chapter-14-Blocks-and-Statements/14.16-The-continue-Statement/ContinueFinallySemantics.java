/*
 * @test
 * @summary JLS 14.16 (Java SE 8): finally clauses of try statements within the
 *          continue target execute before control is transferred to the loop
 *          continuation point, and abrupt completion of a finally clause
 *          disrupts the transfer initiated by continue.
 * @run main ContinueFinallySemantics
 */

public class ContinueFinallySemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            try {
                continue;
            } finally {
                log.append('F');
            }
        }
        check("FFF".equals(log.toString()), "finally runs on each continue: " + log);

        // Labeled continue also executes finally clauses before transferring.
        log.setLength(0);
        outer:
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                try {
                    continue outer;
                } finally {
                    log.append(i);
                }
            }
        }
        check("01".equals(log.toString()), "finally runs before labeled continue: " + log);

        // Abrupt completion of finally discards the continue and propagates.
        boolean caught = false;
        int iterations = 0;
        try {
            for (int i = 0; i < 3; i++) {
                iterations++;
                try {
                    continue;
                } finally {
                    throw new RuntimeException("finally");
                }
            }
        } catch (RuntimeException e) {
            caught = "finally".equals(e.getMessage());
        }
        check(caught && iterations == 1,
                "abrupt finally discards continue and exits the loop: iterations=" + iterations);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
