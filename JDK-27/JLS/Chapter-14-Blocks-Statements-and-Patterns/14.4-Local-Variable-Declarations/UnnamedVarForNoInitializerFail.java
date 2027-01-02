/*
 * @test
 * @summary JLS 14.4: a local variable declaration in the header of a basic for
 *          statement that does not include an Identifier and does not have an
 *          initializer is a compile-time error.
 * @compile/fail/ref=UnnamedVarForNoInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnnamedVarForNoInitializerFail.java
 */

class UnnamedVarForNoInitializerFail {
    void m() {
        for (int _;;) break;
    }
}
