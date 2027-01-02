/*
 * @test
 * @summary JLS 9.4: it is a compile-time error if an interface method
 *          declaration that contains the keyword abstract also contains the
 *          keyword strictfp.
 * @compile/fail/ref=InterfaceMethodAbstractStrictfp.out -XDrawDiagnostics -Xlint:none -J-Duser.language=en -J-Duser.country=US InterfaceMethodAbstractStrictfp.java
 */

interface InterfaceMethodAbstractStrictfp {
    abstract strictfp void m();
}
