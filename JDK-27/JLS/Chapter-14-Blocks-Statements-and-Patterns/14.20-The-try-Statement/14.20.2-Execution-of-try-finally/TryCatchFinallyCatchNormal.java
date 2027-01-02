/*
 * @test
 * @summary JLS 14.20.2: if the catch block completes normally, the finally
 *          block is executed, and if finally completes normally the try
 *          statement completes normally.
 * @run main TryCatchFinallyCatchNormal
 */

public class TryCatchFinallyCatchNormal {
    static StringBuilder log = new StringBuilder();

    static int run() {
        int r;
        try {
            log.append("try");
            throw new IllegalStateException("x");
        } catch (IllegalStateException e) {
            log.append("catch");
            r = 1;
        } finally {
            log.append("finally");
        }
        return r;
    }

    public static void main(String[] args) {
        int r = run();
        if (r != 1) throw new AssertionError("r == " + r);
        if (!"trycatchfinally".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
