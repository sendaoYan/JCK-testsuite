/*
 * @test
 * @summary JLS 9.4: it is a compile-time error for the body of an interface
 *          declaration to declare two methods with override-equivalent
 *          signatures.
 * @compile/fail/ref=InterfaceMethodDuplicateOverrideEquivalent.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodDuplicateOverrideEquivalent.java
 */

interface InterfaceMethodDuplicateOverrideEquivalent {
    void m(int x);
    void m(int y);   // error: override-equivalent with m(int)
}
