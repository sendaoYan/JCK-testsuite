/*
 * @test
 * @summary JLS 14.8 (Java SE 8): a parenthesized expression is not a statement
 *          expression, so (x = 1); is a compile-time error.
 * @compile/fail/ref=ExpressionStatementParenthesizedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExpressionStatementParenthesizedFail.java
 */

class ExpressionStatementParenthesizedFail {
    void m() {
        int x = 0;
        (x = 1);   // error: not a statement
    }
}
