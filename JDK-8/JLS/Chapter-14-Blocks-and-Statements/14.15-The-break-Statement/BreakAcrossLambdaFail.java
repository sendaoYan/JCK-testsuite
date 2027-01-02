/*
 * @test
 * @summary JLS 14.15 (Java SE 8): a break statement must refer to a label
 *          within the immediately enclosing method, constructor, initializer,
 *          or lambda body; there are no non-local jumps, so a lambda body may
 *          not break to a label outside the lambda.
 * @compile/fail/ref=BreakAcrossLambdaFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BreakAcrossLambdaFail.java
 */

class BreakAcrossLambdaFail {
    void m() {
        l: {
            Runnable r = () -> {
                break l;   // error: label l is not in the lambda body
            };
            r.run();
        }
    }
}
