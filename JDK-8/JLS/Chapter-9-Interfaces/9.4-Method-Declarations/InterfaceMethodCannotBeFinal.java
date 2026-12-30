/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error if an interface method is
 *          declared final.
 * @compile/fail/ref=InterfaceMethodCannotBeFinal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodCannotBeFinal.java
 */

interface InterfaceMethodCannotBeFinal {
    final void m();   // error: modifier final not allowed here
}
