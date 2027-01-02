/*
 * @test
 * @summary JLS 14.20.3.2: in an extended try-with-resources statement, all
 *          resources have been closed by the time the finally block is
 *          executed.
 * @run main ExtendedTryWithResourcesFinallyAfterClose
 */

public class ExtendedTryWithResourcesFinallyAfterClose {
    static StringBuilder log = new StringBuilder();

    static class R implements AutoCloseable {
        final String id;
        R(String id) { this.id = id; }
        public void close() { log.append("close").append(id).append(';'); }
    }

    public static void main(String[] args) {
        try (R a = new R("A"); R b = new R("B")) {
            log.append("body;");
        } finally {
            log.append("finally;");
        }
        if (!"body;closeB;closeA;finally;".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
