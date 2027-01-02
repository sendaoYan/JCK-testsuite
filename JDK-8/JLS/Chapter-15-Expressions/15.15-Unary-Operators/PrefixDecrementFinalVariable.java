/*
 * @test
 * @summary JLS 15.15.2 (Java SE 8): a variable declared final cannot be
 *          decremented, so --f is a compile-time error.
 * @compile/fail/ref=PrefixDecrementFinalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrefixDecrementFinalVariable.java
 */

class PrefixDecrementFinalVariable {
    void m() {
        final int f = 1;
        --f;
    }
}
