/*
 * @test
 * @summary JLS 18.5.1 (Java SE 8): a generic method with two parameters cannot
 *          be applicable to an invocation with one argument; the arity
 *          mismatch makes the invocation a compile-time error.
 * @compile/fail/ref=GenericArityMismatchFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GenericArityMismatchFail.java
 */

class GenericArityMismatchFail {
    static <T> String g(T a, T b) { return "T,T"; }

    void m() {
        g(1);   // error: method g cannot be applied to given types
    }
}
