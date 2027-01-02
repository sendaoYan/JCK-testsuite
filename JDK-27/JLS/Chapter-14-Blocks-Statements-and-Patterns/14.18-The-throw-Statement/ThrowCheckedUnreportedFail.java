/*
 * @test
 * @summary JLS 14.18: a checked exception thrown by a throw statement must be
 *          caught by an enclosing try statement or declared in the throws
 *          clause of the enclosing method or constructor.
 * @compile/fail/ref=ThrowCheckedUnreportedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowCheckedUnreportedFail.java
 */

class ThrowCheckedUnreportedFail {
    void m() {
        throw new Exception();
    }
}
