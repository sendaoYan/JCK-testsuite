/*
 * @test
 * @summary JLS 6.3 / 6.5.5.1 (Java SE 27): a class type parameter is in scope
 *          throughout the class body but must not appear in a static context,
 *          so using it as the type of a static field is a compile-time error.
 * @compile/fail/ref=StaticFieldOfTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticFieldOfTypeParameter.java
 */

class StaticFieldOfTypeParameter<T> {
    static T s;   // error: non-static type variable T cannot be referenced from a static context
}
