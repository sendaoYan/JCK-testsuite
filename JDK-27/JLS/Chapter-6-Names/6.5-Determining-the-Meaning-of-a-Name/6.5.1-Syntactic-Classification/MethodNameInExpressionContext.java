/*
 * @test
 * @summary JLS 6.5.1: a method name may appear in an expression only as part
 *          of a method invocation expression (a MethodName appears before the
 *          "(" in a method invocation). Using toString without an invocation is
 *          therefore a compile-time error.
 * @compile/fail/ref=MethodNameInExpressionContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodNameInExpressionContext.java
 */

class MethodNameInExpressionContext {
    void m() {
        Runnable r = toString;   // error: toString is not a variable
    }
}
