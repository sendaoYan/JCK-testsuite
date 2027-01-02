/*
 * @test
 * @summary JLS 14.3: it is a compile-time error if a local class or interface
 *          declaration has the modifier non-sealed.
 * @compile/fail/ref=LocalClassNonSealedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassNonSealedFail.java
 */

class LocalClassNonSealedFail {
    void m() {
        non-sealed class L { }
    }
}
