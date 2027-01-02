/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          access modifier public (nor protected or private). javac enforces
 *          this constraint at parse time: a modifier cannot start a local
 *          class declaration, so the diagnostic is a syntax error rather than
 *          a dedicated "modifier not allowed here" error.
 * @compile/fail/ref=LocalClassAccessModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassAccessModifierFail.java
 */

class LocalClassAccessModifierFail {
    void m() {
        public class L {}   // error: illegal.start.of.expr (modifier not allowed on local class)
    }
}
