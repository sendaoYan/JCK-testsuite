/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error if an abstract
 *          method declaration contains the keyword strictfp.
 * @compile/fail/ref=InterfaceMethodAbstractStrictfp.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodAbstractStrictfp.java
 */

interface InterfaceMethodAbstractStrictfp {
    abstract strictfp void m();   // error: modifier strictfp not allowed here
}
