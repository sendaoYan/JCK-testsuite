/*
 * @test
 * @summary JLS 14.4: it is a compile-time error if final appears more than once
 *          as a modifier for a local variable declaration.
 * @compile/fail/ref=LocalVariableRepeatedFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalVariableRepeatedFinalFail.java
 */

class LocalVariableRepeatedFinalFail {
    void m() {
        final final int x = 1;
    }
}
