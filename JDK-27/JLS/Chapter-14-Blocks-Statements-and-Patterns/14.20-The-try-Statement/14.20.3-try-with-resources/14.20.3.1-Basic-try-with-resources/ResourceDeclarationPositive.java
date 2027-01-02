/*
 * @test
 * @summary JLS 14.20.3: a final or effectively final existing variable may be
 *          used as a resource; an explicitly final declared resource is legal;
 *          and a resource specification may declare more than one unnamed
 *          local variable.
 * @run main ResourceDeclarationPositive
 */

public class ResourceDeclarationPositive {
    static StringBuilder log = new StringBuilder();

    static class R implements AutoCloseable {
        final String id;
        R(String id) { this.id = id; }
        public void close() { log.append("close").append(id).append(';'); }
    }

    public static void main(String[] args) {
        final R a = new R("A");
        try (a) {
            log.append("body;");
        }
        if (!"body;closeA;".equals(log.toString())) throw new AssertionError("final: " + log);

        log.setLength(0);
        R b = new R("B");
        try (b) {
            log.append("body;");
        }
        if (!"body;closeB;".equals(log.toString())) throw new AssertionError("effectively final: " + log);

        log.setLength(0);
        try (R _ = new R("C"); R _ = new R("D")) {
            log.append("body;");
        }
        if (!"body;closeD;closeC;".equals(log.toString())) throw new AssertionError("unnamed: " + log);

        log.setLength(0);
        try (final R c = new R("E")) {
            log.append("body;");
        }
        if (!"body;closeE;".equals(log.toString())) throw new AssertionError("final decl: " + log);
        System.out.println("PASS");
    }
}
