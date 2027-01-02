/*
 * @test
 * @summary JLS 14.14.1.1: if evaluation of a ForInit statement expression
 *          completes abruptly, the for statement completes abruptly for the
 *          same reason and ForInit expressions to its right are not evaluated.
 * @run main ForInitAbruptStopsRight
 */

public class ForInitAbruptStopsRight {
    static StringBuilder log = new StringBuilder();
    static int log(int v) { log.append(v); return v; }
    static int boom() { log.append('X'); throw new IllegalStateException("init-boom"); }

    public static void main(String[] args) {
        try {
            for (log(1), boom(), log(3); ; ) { break; }
            throw new AssertionError("expected IllegalStateException");
        } catch (IllegalStateException e) {
            if (!"init-boom".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        if (!"1X".equals(log.toString())) throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
