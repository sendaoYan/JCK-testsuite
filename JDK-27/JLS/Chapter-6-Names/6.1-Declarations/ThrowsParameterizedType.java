/*
 * @test
 * @summary JLS 6.1: a throws clause is a non-generic context, so a reference to
 *          a generic class denotes the class itself; type arguments are not
 *          allowed in a throws clause.
 * @compile/fail/ref=ThrowsParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowsParameterizedType.java
 */

class Box<T> {}

class ThrowsParameterizedType<T> {
    void m() throws Box<T> {}   // error: type arguments in throws clause
}
