/*
 * @test
 * @summary JLS 6.5.6.2: if Q in a qualified expression name Q.Id is a package
 *          name, a compile-time error occurs. Here java.lang is reclassified as
 *          a package name and used as an expression.
 * @compile/fail/ref=PackageQualifiedExpressionName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PackageQualifiedExpressionName.java
 */

class PackageQualifiedExpressionName {
    void m() {
        Object o = java.lang;   // error: java.lang is a package name, not an expression
    }
}
