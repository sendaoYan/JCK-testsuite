/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          modifier sealed or non-sealed.
 * @compile/fail/ref=LocalClassSealedModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassSealedModifierFail.java
 */

class LocalClassSealedModifierFail {
    void m() {
        sealed class L {}   // error: sealed not allowed on a local class
    }
}
