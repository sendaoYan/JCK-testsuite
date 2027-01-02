/*
 * @test
 * @summary JLS 15.14.3 (Java SE 8): a variable declared final cannot be
 *          decremented, so f-- is a compile-time error.
 * @compile/fail/ref=PostfixDecrementFinalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixDecrementFinalVariable.java
 */

class PostfixDecrementFinalVariable {
    void m() {
        final int f = 1;
        f--;
    }
}
