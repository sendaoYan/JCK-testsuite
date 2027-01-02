/*
 * @test
 * @summary JLS 14.14.1.2: if evaluation of a ForUpdate expression completes
 *          abruptly, the for statement completes abruptly for the same reason
 *          and ForUpdate expressions to its right are not evaluated.
 * @run main ForUpdateAbruptStopsRight
 */

public class ForUpdateAbruptStopsRight {
    static StringBuilder log = new StringBuilder();
    static int log(int v) { log.append(v); return v; }
    static int boom() { log.append('X'); throw new IllegalStateException("update-boom"); }

    public static void main(String[] args) {
        try {
            for (int i = 0; i < 1; log(1), boom(), log(3)) {
                log.append('b');
            }
            throw new AssertionError("expected IllegalStateException");
        } catch (IllegalStateException e) {
            if (!"update-boom".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        if (!"b1X".equals(log.toString())) throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
