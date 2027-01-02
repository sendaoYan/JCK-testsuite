/*
 * @test
 * @summary JLS 9.4.1: a static method declared in an interface cannot hide a
 *          public instance method of a superinterface type.
 * @compile/fail/ref=InterfaceStaticCannotHideInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticCannotHideInstanceMethod.java
 */

interface A {
    default void m() {}
}

interface B extends A {
    static void m() {}   // error: static method clashes with instance method
}
