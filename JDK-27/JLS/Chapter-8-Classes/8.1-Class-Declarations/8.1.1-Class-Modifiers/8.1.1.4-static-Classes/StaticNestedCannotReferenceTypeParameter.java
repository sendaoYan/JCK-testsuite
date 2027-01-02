/*
 * @test
 * @summary JLS 8.1.1.4: references from a static nested class to type
 *          parameters of a lexically enclosing class declaration are
 *          disallowed.
 * @compile/fail/ref=StaticNestedCannotReferenceTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticNestedCannotReferenceTypeParameter.java
 */

class Outer<T> {
    static class N {
        T t;   // error: non-static type variable T cannot be referenced
    }
}
