/*
 * @test
 * @summary JLS 15.16 (Java SE 8): the first type in an intersection cast
 *          must denote a class or interface type; a type variable cannot be
 *          followed by additional bounds.
 * @compile/fail/ref=IntersectionCastTypeVariableFirst.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionCastTypeVariableFirst.java
 */

class IntersectionCastTypeVariableFirst<T> {
    Object o(T x) {
        return (T & java.lang.Runnable) x;   // error: type variable cannot be followed by bounds
    }
}
