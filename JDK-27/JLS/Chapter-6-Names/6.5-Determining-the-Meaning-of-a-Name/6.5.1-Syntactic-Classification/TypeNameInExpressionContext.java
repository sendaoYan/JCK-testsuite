/*
 * @test
 * @summary JLS 6.5.1: a name is syntactically classified as an ExpressionName
 *          when it is a PostfixExpression. A class name such as String is not
 *          an expression, so using it alone on the right-hand side of an
 *          assignment is a compile-time error (a class name may appear in an
 *          expression only as part of a class literal, qualified this, instance
 *          creation, array creation, cast, instanceof, enum constant, or
 *          qualified name).
 * @compile/fail/ref=TypeNameInExpressionContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameInExpressionContext.java
 */

class TypeNameInExpressionContext {
    void m() {
        int x = String;   // error: String is not a variable
    }
}
