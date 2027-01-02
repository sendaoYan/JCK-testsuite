/*
 * @test
 * @summary JLS 14.20.3 (Java SE 8): it is a compile-time error if final appears
 *          more than once as a modifier for a variable declared in a resource
 *          specification.
 * @compile/fail/ref=TryResourceRepeatedFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryResourceRepeatedFinalFail.java
 */

class TryResourceRepeatedFinalFail {
    static class Res implements AutoCloseable {
        public void close() { }
    }
    void m() {
        try (final final Res r = new Res()) {   // error: repeated modifier
        }
    }
}
