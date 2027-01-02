/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): if TypeArguments is present to the left of
 *          super, it is a compile-time error if any of the type arguments are
 *          wildcards. javac 8 rejects the wildcard syntactically, so the
 *          diagnostic baseline contains the parser diagnostics for super<?>(1).
 * @compile/fail/ref=QualifiedSuperWildcardTypeArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperWildcardTypeArguments.java
 */

class WildcardSuper<T> {}

class QualifiedSuperWildcardTypeArguments extends WildcardSuper<String> {
    QualifiedSuperWildcardTypeArguments() {
        super<?>(1);   // error: wildcard type argument to superclass constructor invocation
    }
}
