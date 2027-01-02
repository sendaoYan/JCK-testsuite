/*
 * @test
 * @summary JLS 15.14.2/15.26: a final variable cannot be assigned to; the
 *          postfix increment of a final local variable is a compile-time
 *          error.
 * @compile/fail/ref=PostfixIncrementFinalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementFinalVariable.java
 */

class PostfixIncrementFinalVariable {
    void m() {
        final int f = 1;
        f++;
    }
}
