/*
 * @test
 * @summary JLS 14.20.3: if a resource fails to initialize, all resources
 *          initialized so far are closed in reverse order and the initializer
 *          exception is thrown.
 * @run main ResourceInitFailureClosesInitialized
 */

import java.util.Arrays;

public class ResourceInitFailureClosesInitialized {
    static StringBuilder log = new StringBuilder();

    static class R implements AutoCloseable {
        final String id;
        R(String id) { this.id = id; log.append("init").append(id).append(';'); }
        public void close() { log.append("close").append(id).append(';'); }
    }

    static class ThrowingInit implements AutoCloseable {
        ThrowingInit(String id) {
            log.append("init").append(id).append(';');
            throw new IllegalStateException("init-" + id);
        }
        public void close() { log.append("closeThrowing;"); }
    }

    public static void main(String[] args) {
        try (R a = new R("A"); R b = new R("B"); ThrowingInit c = new ThrowingInit("C")) {
            log.append("body;");
            throw new AssertionError("body should not run");
        } catch (IllegalStateException e) {
            if (!"init-C".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
            if (e.getSuppressed().length != 0)
                throw new AssertionError("unexpected suppressed: " + Arrays.toString(e.getSuppressed()));
        }
        if (!"initA;initB;initC;closeB;closeA;".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
