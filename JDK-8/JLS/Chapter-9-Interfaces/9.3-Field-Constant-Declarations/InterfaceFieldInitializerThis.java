/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8): it is a compile-time error if the keyword
 *          this occurs in the initializer of an interface field, unless the
 *          occurrence is within the body of an anonymous class.
 * @compile/fail/ref=InterfaceFieldInitializerThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldInitializerThis.java
 */

interface InterfaceFieldInitializerThis {
    Object o = this;   // error: non-static variable this cannot be referenced from a static context
}
