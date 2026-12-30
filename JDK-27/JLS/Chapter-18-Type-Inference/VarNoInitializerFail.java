/*
 * @test
 * @summary JLS 14.4.1 / 18: a local variable declared with var must have an
 *          initializer so its type can be inferred.
 * @compile/fail/ref=VarNoInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VarNoInitializerFail.java
 */

class VarNoInitializerFail {
    void m() {
        var x;   // error: cannot infer type for local variable x
    }
}
