/*
 * @test
 * @summary JLS 14.21: it is a compile-time error if the yield target contains
 *          a method that encloses the yield statement (no non-local jumps).
 * @compile/fail/ref=YieldInLocalClassMethodFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US YieldInLocalClassMethodFail.java
 */

class YieldInLocalClassMethodFail {
    int m(int x) {
        return switch (x) {
            default -> {
                class L { int f() { yield 1; } }
                yield new L().f();
            }
        };
    }
}
