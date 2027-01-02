/*
 * @test
 * @summary JLS 14.20.3: an existing variable referred to in a resource
 *          specification must be definitely assigned before the
 *          try-with-resources statement.
 * @compile/fail/ref=ResourceExistingVarNotDAFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceExistingVarNotDAFail.java
 */

class ResourceExistingVarNotDAFail {
    static class R implements AutoCloseable {
        public void close() { }
    }

    void m() {
        R a;
        try (a) {
        }
    }
}
