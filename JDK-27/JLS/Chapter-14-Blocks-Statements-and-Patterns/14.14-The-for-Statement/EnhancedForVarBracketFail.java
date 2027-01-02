/*
 * @test
 * @summary JLS 14.14.2: the VariableDeclaratorId of an enhanced for header has
 *          no bracket pairs if the LocalVariableType is var.
 * @compile/fail/ref=EnhancedForVarBracketFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnhancedForVarBracketFail.java
 */

class EnhancedForVarBracketFail {
    void m(int[] a) {
        for (var x[] : a) { }
    }
}
