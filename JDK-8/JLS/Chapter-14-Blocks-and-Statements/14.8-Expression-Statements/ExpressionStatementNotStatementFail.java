/*
 * @test
 * @summary JLS 14.8 (Java SE 8): only statement expressions (assignment,
 *          pre/post increment or decrement, method invocation, class instance
 *          creation) may be used as expression statements; an additive
 *          expression followed by a semicolon is a compile-time error.
 * @compile/fail/ref=ExpressionStatementNotStatementFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExpressionStatementNotStatementFail.java
 */

class ExpressionStatementNotStatementFail {
    void m() {
        int x = 0;
        x + 1;   // error: not a statement
    }
}
