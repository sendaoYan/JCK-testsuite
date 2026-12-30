/*
 * @test
 * @summary JLS 18.5.4 / 15.12.2.5 (Java SE 8): when two applicable overloads are
 *          equally specific, the invocation is ambiguous and is a compile-time
 *          error.
 * @compile/fail/ref=AmbiguousOverloadFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousOverloadFail.java
 */

class AmbiguousOverloadFail {
    static void m(int i, long l) {}
    static void m(long l, int i) {}

    void x() {
        m(1, 1);   // error: reference to m is ambiguous
    }
}
