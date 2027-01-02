/*
 * @test
 * @summary JLS 14.4: it is a compile-time error if the LocalVariableType is var
 *          and the VariableDeclaratorId has one or more bracket pairs.
 * @compile/fail/ref=VarBracketIdFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VarBracketIdFail.java
 */

class VarBracketIdFail {
    void m() {
        var d[] = new int[4];
    }
}
