/*
 * @test
 * @summary JLS 6.5.1 (Java SE 8): a method name may appear in an expression
 *          only as part of a method invocation expression. Math.max is
 *          reclassified as an expression name and Math has no field max, so
 *          using it as a field access is a compile-time error.
 * @compile/fail/ref=MethodNameNotExpressionNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodNameNotExpressionNegative.java
 */

class MethodNameNotExpressionNegative {
    Object o = Math.max;
}
