/*
 * @test
 * @summary JLS 8.4.3.2: unqualified references to type parameters of a lexically
 *          enclosing declaration from a static context are disallowed.
 * @compile/fail/ref=StaticMethodCannotReferenceTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotReferenceTypeParameter.java
 */

class StaticMethodCannotReferenceTypeParameter<T> {
    static void m(T t) {}   // error: non-static type variable T cannot be referenced
}
