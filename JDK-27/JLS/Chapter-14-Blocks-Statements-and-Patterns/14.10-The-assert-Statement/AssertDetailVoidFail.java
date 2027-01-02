/*
 * @test
 * @summary JLS 14.10: Expression2 of an assert statement must not be void.
 * @compile/fail/ref=AssertDetailVoidFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssertDetailVoidFail.java
 */

class AssertDetailVoidFail {
    void v() { }

    void m() {
        assert false : v();
    }
}
