/*
 * @test
 * @summary JLS 14.20.3: the VariableDeclarator of a resource specification
 *          must have an initializer.
 * @compile/fail/ref=ResourceNoInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceNoInitializerFail.java
 */

class ResourceNoInitializerFail {
    void m() {
        try (AutoCloseable a) {
        }
    }
}
