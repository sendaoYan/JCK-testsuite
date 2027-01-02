/*
 * @test
 * @summary JLS 9.4.1.3: if an interface inherits a default method whose
 *          signature is override-equivalent with an abstract method inherited
 *          by the interface, a compile-time error occurs.
 * @compile/fail/ref=InterfaceInheritDefaultAndAbstract.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInheritDefaultAndAbstract.java
 */

interface A {
    default void m() {}
}

interface B {
    void m();
}

interface C extends A, B {}   // error: inherits both default and abstract m()
