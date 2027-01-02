/*
 * @test
 * @summary JLS 16.1.10: no rule allows V to be definitely unassigned before a
 *          lambda body, so assigning a blank final local variable inside a
 *          lambda body is a compile-time error.
 * @compile/fail/ref=LambdaBodyBlankFinalAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBodyBlankFinalAssignFail.java
 */

class LambdaBodyBlankFinalAssignFail {
    void m() {
        final int k;
        Runnable r = () -> {
            k = 1;   // error: variable k might already have been assigned
        };
        r.run();
    }
}
