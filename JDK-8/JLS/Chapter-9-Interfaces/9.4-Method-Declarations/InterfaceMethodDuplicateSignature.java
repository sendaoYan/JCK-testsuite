/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error for the body of an
 *          interface to declare two methods with override-equivalent
 *          signatures.
 * @compile/fail/ref=InterfaceMethodDuplicateSignature.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodDuplicateSignature.java
 */

interface InterfaceMethodDuplicateSignature {
    void m(int x);
    void m(int y);   // error: m(int) is already defined
}
