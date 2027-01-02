/*
 * @test
 * @summary JLS 14.20.3: the VariableDeclaratorId of a resource declared in a
 *          resource specification must have no bracket pairs; here the array
 *          type also is not a subtype of AutoCloseable.
 * @compile/fail/ref=ResourceBracketIdFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceBracketIdFail.java
 */

class ResourceBracketIdFail {
    static class R implements AutoCloseable {
        public void close() { }
    }

    void m() {
        try (R a[] = null) {
        }
    }
}
