/*
 * @test
 * @summary JLS 15.11.1 (Java SE 8): "If the identifier names several
 *          accessible member fields in type T, then the field access is
 *          ambiguous and a compile-time error occurs."
 * @compile/fail/ref=AmbiguousFieldAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousFieldAccess.java
 */

class AmbiguousFieldAccess {
    interface A { int x = 1; }
    interface B { int x = 2; }
    static class C implements A, B { }

    int m(C c) {
        return c.x;   // error: reference to x is ambiguous
    }
}
