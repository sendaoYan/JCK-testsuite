/*
 * @test
 * @summary JLS 8.4.3.3 (Java SE 8): it is a compile-time error to attempt to
 *          hide a final method.
 * @compile/fail/ref=HideFinalStaticMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US HideFinalStaticMethod.java
 */
class A {
    static final void m() { }
}
class B extends A {
    static void m() { }   // error: cannot hide final method
}
