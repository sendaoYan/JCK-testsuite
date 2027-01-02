/*
 * @test
 * @summary JLS 14.20.3: an exception from the closing of one resource does not
 *          prevent the closing of other resources; when the try block completes
 *          normally, the exception from the rightmost failing close is thrown
 *          and the others are suppressed on it.
 * @run main ResourceCloseFailureDoesNotPreventOthers
 */

import java.util.Arrays;

public class ResourceCloseFailureDoesNotPreventOthers {
    static StringBuilder log = new StringBuilder();

    static class R implements AutoCloseable {
        final String id;
        final boolean failClose;
        R(String id, boolean failClose) { this.id = id; this.failClose = failClose; }
        public void close() {
            log.append("close").append(id).append(';');
            if (failClose) throw new IllegalStateException("close-" + id);
        }
    }

    public static void main(String[] args) {
        try (R a = new R("A", true); R b = new R("B", true)) {
            log.append("body;");
        } catch (IllegalStateException e) {
            if (!"close-B".equals(e.getMessage()))
                throw new AssertionError("primary: " + e.getMessage());
            if (e.getSuppressed().length != 1)
                throw new AssertionError("suppressed: " + Arrays.toString(e.getSuppressed()));
            Throwable s = e.getSuppressed()[0];
            if (!(s instanceof IllegalStateException) || !"close-A".equals(s.getMessage()))
                throw new AssertionError("suppressed[0]: " + s);
        }
        if (!"body;closeB;closeA;".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
