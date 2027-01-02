/*
 * @test
 * @summary JLS 9.2: it is a compile-time error if an interface explicitly
 *          declares a method with a signature override-equivalent to a public
 *          method of Object but with a different return type.
 * @compile/fail/ref=InterfaceDeclaresObjectMethodWrongReturnType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceDeclaresObjectMethodWrongReturnType.java
 */

interface InterfaceDeclaresObjectMethodWrongReturnType {
    long hashCode();   // error: override-equivalent with Object.hashCode(), int
}
