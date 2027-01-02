/*
 * @test
 * @summary JLS 16.1.10: V is definitely assigned before the body of a lambda
 *          expression iff V is definitely assigned before the lambda
 *          expression; a local that is only assigned after the lambda
 *          expression is not definitely assigned inside the lambda body.
 * @compile/fail/ref=LambdaBodyUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBodyUnassignedFail.java
 */

class LambdaBodyUnassignedFail {
    void m() {
        int x;
        Runnable r = () -> {
            int y = x;   // error: variable x might not have been initialized
        };
        x = 1;
        r.run();
    }
}
