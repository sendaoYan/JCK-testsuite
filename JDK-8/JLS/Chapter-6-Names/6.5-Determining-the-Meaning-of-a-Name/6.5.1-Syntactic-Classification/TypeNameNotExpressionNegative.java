/*
 * @test
 * @summary JLS 6.5.1 (Java SE 8): the name of a class or interface type may
 *          appear in an expression only as part of a class literal, qualified
 *          this, class instance creation, array creation, cast, instanceof,
 *          enum constant, or qualified name. A bare type name Math is not an
 *          expression, so it is a compile-time error.
 * @compile/fail/ref=TypeNameNotExpressionNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameNotExpressionNegative.java
 */

class TypeNameNotExpressionNegative {
    Object o = Math;
}
