/*
 * @test
 * @summary JLS 14.21: it is a compile-time error if the Expression of a yield
 *          statement is void.
 * @compile/fail/ref=YieldVoidFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US YieldVoidFail.java
 */

class YieldVoidFail {
    void v() { }

    int m(int x) {
        return switch (x) {
            default -> { yield v(); }
        };
    }
}
