/*
 * @test
 * @summary JLS 14.20.2 (Example 14.20.2-1): if the thrown value is not
 *          assignment compatible with any catch clause, the finally block is
 *          executed and then the thrown value propagates.
 * @run main TryCatchFinallyUncaughtWithFinally
 */

public class TryCatchFinallyUncaughtWithFinally {
    static class BlewIt extends Exception {
        BlewIt() { }
        BlewIt(String s) { super(s); }
    }

    static StringBuilder log = new StringBuilder();

    static void blowUp() throws BlewIt {
        throw new NullPointerException("npe");
    }

    public static void main(String[] args) {
        try {
            try {
                blowUp();
            } catch (BlewIt b) {
                log.append("Caught BlewIt");
            } finally {
                log.append("Uncaught Exception");
            }
            throw new AssertionError("NullPointerException should propagate");
        } catch (NullPointerException e) {
            if (!"npe".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        if (!"Uncaught Exception".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
