/*
 * @test
 * @summary JLS 6.5.1 (Java SE 8): the name of a package may appear in an
 *          expression only as part of a qualified name for a class or
 *          interface type. A bare package name java.util is not an expression,
 *          so it is a compile-time error.
 * @compile/fail/ref=PackageNameNotExpressionNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PackageNameNotExpressionNegative.java
 */

class PackageNameNotExpressionNegative {
    Object o = java.util;
}
