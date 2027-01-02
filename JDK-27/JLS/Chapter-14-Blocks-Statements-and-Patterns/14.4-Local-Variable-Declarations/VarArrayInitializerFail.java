/*
 * @test
 * @summary JLS 14.4: it is a compile-time error if the LocalVariableType is var
 *          and the initializer is an ArrayInitializer.
 * @compile/fail/ref=VarArrayInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VarArrayInitializerFail.java
 */

class VarArrayInitializerFail {
    void m() {
        var f = { 6 };
    }
}
