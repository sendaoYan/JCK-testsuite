/*
 * @test
 * @summary JLS 14.20.3: the VariableDeclaratorList of a resource declared in a
 *          resource specification must consist of a single VariableDeclarator.
 * @compile/fail/ref=ResourceMultipleDeclaratorsFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceMultipleDeclaratorsFail.java
 */

class ResourceMultipleDeclaratorsFail {
    static class R implements AutoCloseable {
        public void close() { }
    }

    void m() {
        try (R a = new R(), b = new R()) {
        }
    }
}
