/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          access modifier protected. javac enforces this at parse time, so the
 *          diagnostic is a syntax error (illegal.start.of.expr).
 * @compile/fail/ref=LocalClassProtectedModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassProtectedModifierFail.java
 */

class LocalClassProtectedModifierFail {
    void m() {
        protected class L {}   // error: illegal.start.of.expr (modifier not allowed on local class)
    }
}
