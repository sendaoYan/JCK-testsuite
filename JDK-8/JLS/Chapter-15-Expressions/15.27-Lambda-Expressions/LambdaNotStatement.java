/*
 * @test
 * @summary JLS 15.27 (Java SE 8): "It is a compile-time error if a lambda
 *          expression occurs in a program in someplace other than an
 *          assignment context (§5.2), an invocation context (§5.3), or a
 *          casting context (§5.5)."  An expression statement is none of
 *          these.
 * @compile/fail/ref=LambdaNotStatement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaNotStatement.java
 */

class LambdaNotStatement {
    void m() {
        x -> x;   // error: not a statement
    }
}
