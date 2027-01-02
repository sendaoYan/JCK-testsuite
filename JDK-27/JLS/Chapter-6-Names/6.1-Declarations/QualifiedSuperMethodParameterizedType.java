/*
 * @test
 * @summary JLS 6.1: to the left of .Identifier or .super.Identifier in a
 *          qualified method invocation expression is a non-generic context, so
 *          the enclosing class is named X, not X<String>.
 * @compile/fail/ref=QualifiedSuperMethodParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperMethodParameterizedType.java
 */

class X<T> {
    void m() {}
}

class Y extends X<String> {
    void t() {
        X<String>.super.m();   // error: X<String> is not allowed before .super
    }
}
