/*
 * @test
 * @summary JLS 14.20.3: it is a compile-time error for a resource specification
 *          to declare two local variables with the same name.
 * @compile/fail/ref=ResourceDuplicateNameFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResourceDuplicateNameFail.java
 */

class ResourceDuplicateNameFail {
    void m() {
        try (AutoCloseable a = null; AutoCloseable a = null) {
        }
    }
}
