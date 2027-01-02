/*
 * @test
 * @summary JLS 6.1: to the left of .this in a qualified this expression is a
 *          non-generic context, so the enclosing class is named Outer, not
 *          Outer<T>.
 * @compile/fail/ref=QualifiedThisParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedThisParameterizedType.java
 */

class Outer<T> {
    class Inner {
        Object o = Outer<T>.this;   // error: Outer<T> is not allowed before .this
    }
}
