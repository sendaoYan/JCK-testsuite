/*
 * @test
 * @summary JLS 15.15.1 (Java SE 8): a variable declared final cannot be
 *          incremented, so ++f is a compile-time error.
 * @compile/fail/ref=PrefixIncrementFinalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrefixIncrementFinalVariable.java
 */

class PrefixIncrementFinalVariable {
    void m() {
        final int f = 1;
        ++f;
    }
}
