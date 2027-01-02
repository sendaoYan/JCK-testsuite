/*
 * @test
 * @summary JLS 14.20.3: an existing variable referred to in a resource
 *          specification must be final or effectively final.
 * @compile/fail/ref=ResourceExistingVarNotEffectivelyFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceExistingVarNotEffectivelyFinalFail.java
 */

class ResourceExistingVarNotEffectivelyFinalFail {
    static class R implements AutoCloseable {
        public void close() { }
    }

    void m() {
        R a = new R();
        a = new R();
        try (a) {
        }
    }
}
