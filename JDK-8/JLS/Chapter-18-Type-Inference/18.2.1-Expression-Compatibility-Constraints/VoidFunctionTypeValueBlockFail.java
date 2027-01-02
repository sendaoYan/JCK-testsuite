/*
 * @test
 * @summary JLS 18.2.1 (Java SE 8): if the function type's result is void and
 *          the lambda body is a block that is not void-compatible (here it
 *          contains a return with an Expression), the constraint reduces to
 *          false.
 * @compile/fail/ref=VoidFunctionTypeValueBlockFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VoidFunctionTypeValueBlockFail.java
 */

class VoidFunctionTypeValueBlockFail {
    void m() {
        Runnable r = () -> { return 1; };   // error: unexpected return value
    }
}
