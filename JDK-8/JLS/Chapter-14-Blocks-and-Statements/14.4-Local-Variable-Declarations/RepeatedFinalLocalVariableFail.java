/*
 * @test
 * @summary JLS 14.4 (Java SE 8): it is a compile-time error if final appears more
 *          than once as a modifier for a local variable declaration.
 * @compile/fail/ref=RepeatedFinalLocalVariableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatedFinalLocalVariableFail.java
 */

class RepeatedFinalLocalVariableFail {
    void m() {
        final final int x = 1;   // error: repeated modifier
    }
}
