/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          modifier static. javac enforces this constraint at parse time: a
 *          modifier cannot start a local class declaration, so the diagnostic
 *          is a syntax error (illegal.start.of.expr).
 * @compile/fail/ref=LocalClassStaticModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassStaticModifierFail.java
 */

class LocalClassStaticModifierFail {
    void m() {
        static class L {}   // error: illegal.start.of.expr (modifier not allowed on local class)
    }
}
