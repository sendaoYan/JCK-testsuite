/*
 * @test
 * @summary JLS 14.20.3.2: a catch clause of an extended try-with-resources
 *          statement can catch an exception due to the initialization of a
 *          resource; resources initialized so far are closed before the catch.
 * @run main ExtendedTryWithResourcesCatchInitException
 */

public class ExtendedTryWithResourcesCatchInitException {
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
        boolean caught = false;
        try (R a = new R("A"); ThrowingInit b = new ThrowingInit("B")) {
            log.append("body;");
        } catch (IllegalStateException e) {
            caught = "init-B".equals(e.getMessage());
        }
        if (!caught) throw new AssertionError("catch did not catch initialization exception");
        if (!"initA;initB;closeA;".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
