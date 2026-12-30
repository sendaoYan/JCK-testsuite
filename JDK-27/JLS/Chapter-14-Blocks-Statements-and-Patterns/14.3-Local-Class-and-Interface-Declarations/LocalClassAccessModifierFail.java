/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          access modifier public (nor protected or private).
 * @compile/fail/ref=LocalClassAccessModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassAccessModifierFail.java
 */

class LocalClassAccessModifierFail {
    void m() {
        public class L {}   // error: modifier public not allowed here
    }
}
