/*
 * @test
 * @summary JLS 19 (ResourceSpecification): a resource specification may end
 *          with a trailing semicolon after the resource list, both for a single
 *          resource and for multiple resources.
 * @run main TrailingSemicolonTryWithResources
 */

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

public class TrailingSemicolonTryWithResources {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class R implements AutoCloseable {
        final List<String> log;
        final String id;
        R(List<String> log, String id) { this.log = log; this.id = id; }
        public void close() { log.add(id); }
    }

    public static void main(String[] args) throws Exception {
        var in = new ByteArrayInputStream(new byte[] { 7 });
        int v;
        try (var s = in;) {
            v = s.read();
        }
        check(v == 7, "single resource with trailing semicolon");
        List<String> log = new ArrayList<>();
        try (R a = new R(log, "a"); R b = new R(log, "b");) {
            log.add("body");
        }
        check(log.equals(List.of("body", "b", "a")),
              "multiple resources with trailing semicolon");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
