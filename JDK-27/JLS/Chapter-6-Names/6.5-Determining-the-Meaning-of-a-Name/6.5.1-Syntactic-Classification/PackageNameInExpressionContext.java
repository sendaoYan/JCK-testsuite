/*
 * @test
 * @summary JLS 6.5.1: a name is syntactically classified as an ExpressionName
 *          when it is a PostfixExpression. A package name may appear in an
 *          expression only as part of a qualified name for a class or
 *          interface, so using java alone as an expression is an error.
 * @compile/fail/ref=PackageNameInExpressionContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PackageNameInExpressionContext.java
 */

class PackageNameInExpressionContext {
    void m() {
        int y = java;   // error: java is not a variable
    }
}
