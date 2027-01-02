/*
 * @test
 * @summary JLS 14.20.2: if the catch block completes abruptly for reason R and
 *          the finally block completes abruptly for reason S, the try
 *          statement completes abruptly for reason S and R is discarded.
 * @run main TryCatchFinallyCatchThrowsFinallyThrows
 */

public class TryCatchFinallyCatchThrowsFinallyThrows {
    static StringBuilder log = new StringBuilder();

    static void run() {
        try {
            log.append("try");
            throw new IllegalArgumentException("try-exc");
        } catch (IllegalArgumentException e) {
            log.append("catch");
            throw new IllegalStateException("catch-exc");
        } finally {
            log.append("finally");
            throw new UnsupportedOperationException("finally-exc");
        }
    }

    public static void main(String[] args) {
        try {
            run();
            throw new AssertionError("expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            if (!"finally-exc".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        if (!"trycatchfinally".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
