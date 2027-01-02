/*
 * @test
 * @summary JLS 14.20.3: if a resource fails to initialize and closing a
 *          previously initialized resource also throws, the close exception is
 *          added to the suppressed exception list of the initializer exception.
 * @run main ResourceInitFailureSuppressesCloseException
 */

import java.util.Arrays;

public class ResourceInitFailureSuppressesCloseException {
    static StringBuilder log = new StringBuilder();

    static class R implements AutoCloseable {
        final String id;
        final boolean failClose;
        R(String id, boolean failClose) {
            this.id = id;
            this.failClose = failClose;
            log.append("init").append(id).append(';');
        }
        public void close() {
            log.append("close").append(id).append(';');
            if (failClose) throw new IllegalStateException("close-" + id);
        }
    }

    static class ThrowingInit implements AutoCloseable {
        ThrowingInit(String id) {
            log.append("init").append(id).append(';');
            throw new IllegalStateException("init-" + id);
        }
        public void close() { log.append("closeThrowing;"); }
    }

    public static void main(String[] args) {
        try (R a = new R("A", true); ThrowingInit b = new ThrowingInit("B")) {
            log.append("body;");
        } catch (IllegalStateException e) {
            if (!"init-B".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
            if (e.getSuppressed().length != 1)
                throw new AssertionError("suppressed: " + Arrays.toString(e.getSuppressed()));
            Throwable s = e.getSuppressed()[0];
            if (!(s instanceof IllegalStateException) || !"close-A".equals(s.getMessage()))
                throw new AssertionError("suppressed[0]: " + s);
        }
        if (!"initA;initB;closeA;".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
