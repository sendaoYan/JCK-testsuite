/*
 * @test
 * @summary JLS 6.1: to the left of .super:: in a method reference expression is
 *          a non-generic context, so the enclosing class is named X, not
 *          X<String>.
 * @compile/fail/ref=QualifiedSuperMethodRefParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperMethodRefParameterizedType.java
 */

class X<T> {
    void m() {}
}

class Y extends X<String> {
    void t() {
        Runnable r = X<String>.super::m;   // error: X<String> is not allowed before .super::
    }
}
