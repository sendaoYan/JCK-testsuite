/*
 * @test
 * @summary JLS 14.10 (Java SE 8): in the second form of the assert statement,
 *          it is a compile-time error if Expression2 is void.
 * @compile/fail/ref=AssertVoidDetailFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssertVoidDetailFail.java
 */

class AssertVoidDetailFail {
    static void detail() { }
    void m() {
        assert false : detail();   // error: void not allowed here
    }
}
