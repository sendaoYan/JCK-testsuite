/*
 * @test
 * @summary JLS 14.20.3: a local variable declared in a resource specification
 *          is implicitly final and may not be assigned to in the try block.
 * @compile/fail/ref=ResourceReassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceReassignedFail.java
 */

class ResourceReassignedFail {
    static class R implements AutoCloseable {
        public void close() { }
    }

    void m() {
        try (R a = new R()) {
            a = null;
        }
    }
}
