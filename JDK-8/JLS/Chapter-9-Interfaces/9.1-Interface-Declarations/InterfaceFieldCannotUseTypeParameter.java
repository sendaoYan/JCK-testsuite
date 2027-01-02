/*
 * @test
 * @summary JLS 9.1.2 (Java SE 8): it is a compile-time error to refer to a type
 *          parameter of an interface in the declaration of a field of that
 *          interface (interface fields are static).
 * @compile/fail/ref=InterfaceFieldCannotUseTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldCannotUseTypeParameter.java
 */

interface InterfaceFieldCannotUseTypeParameter<T> {
    T x = null;   // error: non-static type variable T cannot be referenced from a static context
}
