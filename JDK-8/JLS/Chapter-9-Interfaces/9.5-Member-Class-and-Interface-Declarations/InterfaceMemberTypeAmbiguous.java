/*
 * @test
 * @summary JLS 9.5 (Java SE 8): an interface may inherit two or more member
 *          type declarations with the same simple name; it is a compile-time
 *          error to refer to any ambiguously inherited class or interface by
 *          its simple name.
 * @compile/fail/ref=InterfaceMemberTypeAmbiguous.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberTypeAmbiguous.java
 */

interface A {
    class C {}
}
interface B {
    class C {}
}
interface D extends A, B {
    C m();   // error: reference to C is ambiguous
}
