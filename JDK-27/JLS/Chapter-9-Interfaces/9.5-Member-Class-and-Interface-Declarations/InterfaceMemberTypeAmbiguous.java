/*
 * @test
 * @summary JLS 9.5: if an interface inherits more than one member class or
 *          interface with the same name, referring to it by simple name inside
 *          the interface body is ambiguous and a compile-time error.
 * @compile/fail/ref=InterfaceMemberTypeAmbiguous.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberTypeAmbiguous.java
 */

interface A {
    class X {}
}

interface B {
    class X {}
}

interface C extends A, B {
    X x = null;   // error: X is ambiguous
}
