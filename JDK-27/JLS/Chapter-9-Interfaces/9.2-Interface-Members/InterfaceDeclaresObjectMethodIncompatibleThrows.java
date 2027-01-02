/*
 * @test
 * @summary JLS 9.2: it is a compile-time error if an interface explicitly
 *          declares a method with a signature override-equivalent to a public
 *          method of Object but with an incompatible throws clause.
 * @compile/fail/ref=InterfaceDeclaresObjectMethodIncompatibleThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceDeclaresObjectMethodIncompatibleThrows.java
 */

interface InterfaceDeclaresObjectMethodIncompatibleThrows {
    int hashCode() throws Exception;   // error: Object.hashCode() throws nothing
}
