/*
 * @test
 * @summary JLS 14.4.1: a local variable declared with var cannot be
 *          initialized with a method reference expression because the
 *          initializer is not in an assignment context.
 * @compile/fail/ref=VarMethodRefFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VarMethodRefFail.java
 */

class VarMethodRefFail {
    void m() {
        var m = String::valueOf;
    }
}
