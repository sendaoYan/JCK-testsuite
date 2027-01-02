/*
 * @test
 * @summary JLS 15.14.2 (Java SE 8): a variable declared final cannot be
 *          incremented (an access to a final variable is a value, not a
 *          variable), so f++ is a compile-time error.
 * @compile/fail/ref=PostfixIncrementFinalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementFinalVariable.java
 */

class PostfixIncrementFinalVariable {
    void m() {
        final int f = 1;
        f++;
    }
}
