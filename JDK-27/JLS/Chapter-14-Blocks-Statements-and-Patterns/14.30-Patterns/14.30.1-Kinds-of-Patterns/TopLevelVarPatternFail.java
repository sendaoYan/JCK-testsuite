/*
 * @test
 * @summary JLS 14.30.1: the LocalVariableType in a top level type pattern must
 *          denote a reference type and must not be var.
 * @compile/fail/ref=TopLevelVarPatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelVarPatternFail.java
 */

class TopLevelVarPatternFail {
    void m(Object o) {
        if (o instanceof var x) { }
    }
}
