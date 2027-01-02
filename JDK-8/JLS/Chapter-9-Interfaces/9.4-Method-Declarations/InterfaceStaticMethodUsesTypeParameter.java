/*
 * @test
 * @summary JLS 9.4 (Java SE 8): it is a compile-time error to use the name of a
 *          type parameter of any surrounding declaration in the header or body
 *          of a static method of an interface.
 * @compile/fail/ref=InterfaceStaticMethodUsesTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodUsesTypeParameter.java
 */

interface InterfaceStaticMethodUsesTypeParameter<T> {
    static void m(T t) {}   // error: non-static type variable T cannot be referenced from a static context
}
