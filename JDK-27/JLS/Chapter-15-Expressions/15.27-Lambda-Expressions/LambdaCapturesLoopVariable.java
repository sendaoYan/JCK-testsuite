/*
 * @test
 * @summary JLS 15.27.2: the restriction that a lambda may only capture final
 *          or effectively final local variables includes standard for-loop
 *          variables (unlike an enhanced-for variable, a standard loop
 *          variable is reassigned by the update part and so is not
 *          effectively final).
 * @compile/fail/ref=LambdaCapturesLoopVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaCapturesLoopVariable.java
 */

class LambdaCapturesLoopVariable {
    interface IntSupplier { int get(); }

    void m(int n) {
        IntSupplier[] fns = new IntSupplier[n];
        for (int i = 0; i < n; i++) {
            fns[i] = () -> i;   // error: local variables referenced from a lambda must be final or effectively final
        }
    }
}
