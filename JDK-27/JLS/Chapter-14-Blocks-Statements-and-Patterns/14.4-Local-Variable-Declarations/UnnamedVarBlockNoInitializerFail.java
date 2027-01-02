/*
 * @test
 * @summary JLS 14.4: a local variable declaration in a block that does not
 *          include an Identifier and does not have an initializer is a
 *          compile-time error.
 * @compile/fail/ref=UnnamedVarBlockNoInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnnamedVarBlockNoInitializerFail.java
 */

class UnnamedVarBlockNoInitializerFail {
    void m() {
        int _;
    }
}
