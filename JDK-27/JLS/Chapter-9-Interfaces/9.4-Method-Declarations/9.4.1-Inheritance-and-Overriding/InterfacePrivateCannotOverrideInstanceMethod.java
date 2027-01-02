/*
 * @test
 * @summary JLS 9.4.1: a private method declared in an interface cannot override
 *          an instance method in a superinterface type; only public methods in
 *          interfaces can be overridden.
 * @compile/fail/ref=InterfacePrivateCannotOverrideInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfacePrivateCannotOverrideInstanceMethod.java
 */

interface A {
    default void m() {}
}

interface B extends A {
    private void m() {}   // error: weaker access privileges
}
