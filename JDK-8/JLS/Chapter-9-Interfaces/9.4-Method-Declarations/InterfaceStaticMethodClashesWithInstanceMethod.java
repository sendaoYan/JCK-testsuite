/*
 * @test
 * @summary JLS 9.4.1 (Java SE 8): it is a compile-time error if an interface
 *          declares a static method whose signature is a subsignature of an
 *          instance method in a superinterface; a static method cannot hide an
 *          instance method of a superinterface.
 * @compile/fail/ref=InterfaceStaticMethodClashesWithInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodClashesWithInstanceMethod.java
 */

interface A {
    void m();
}
interface B extends A {
    static void m() {}   // error: static method clashes with instance method in A
}
