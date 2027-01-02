/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          access modifier private. javac enforces this at parse time, so the
 *          diagnostic is a syntax error (illegal.start.of.expr).
 * @compile/fail/ref=LocalClassPrivateModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassPrivateModifierFail.java
 */

class LocalClassPrivateModifierFail {
    void m() {
        private class L {}   // error: illegal.start.of.expr (modifier not allowed on local class)
    }
}
