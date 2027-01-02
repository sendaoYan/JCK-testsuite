/*
 * @test
 * @summary JLS 15.12 (Java SE 8): "It is a compile-time error if the name to
 *          the left of the rightmost '.' that occurs before the ( in a
 *          MethodInvocation cannot be classified as a TypeName or an
 *          ExpressionName (§6.5.2)."  Here m is the name of a method, not a
 *          type name or a variable name.
 * @compile/fail/ref=IllegalInvocationQualifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IllegalInvocationQualifier.java
 */

class IllegalInvocationQualifier {
    void m() { }

    void n() {
        m.foo();   // error: cannot find symbol: variable m
    }
}
