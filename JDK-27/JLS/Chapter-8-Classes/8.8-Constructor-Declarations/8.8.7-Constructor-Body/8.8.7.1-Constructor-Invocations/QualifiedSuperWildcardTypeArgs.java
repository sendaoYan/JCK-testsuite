/*
 * @test
 * @summary JLS 8.8.7.1: if TypeArguments is present to the left of super, it is a
 *          compile-time error if any of the type arguments are wildcards.
 * @compile/fail/ref=QualifiedSuperWildcardTypeArgs.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperWildcardTypeArgs.java
 */
class WildcardOuter<T> {
    class Inner {}
}

class WildcardChild extends WildcardOuter<String>.Inner {
    WildcardChild(WildcardOuter<String> x) {
        x.<?>super();   // error: wildcard type argument (javac rejects it syntactically)
    }
}
