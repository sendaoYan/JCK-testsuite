/*
 * @test
 * @summary JLS 14.20.3: the type of a resource declared in a resource
 *          specification must be a subtype of AutoCloseable.
 * @compile/fail/ref=ResourceNotAutoCloseableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceNotAutoCloseableFail.java
 */

class ResourceNotAutoCloseableFail {
    void m() {
        try (Object o = new Object()) {
        }
    }
}
