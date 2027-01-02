/*
 * @test
 * @summary JLS 15.12 (Java SE 8): "If TypeArguments is present to the left
 *          of Identifier, then it is a compile-time error if any of the type
 *          arguments are wildcards (§4.5.1)."
 * @compile/fail/ref=WildcardTypeArgumentInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTypeArgumentInvocation.java
 */

class WildcardTypeArgumentInvocation {
    Object o = java.util.Collections.<?>emptyList();   // error: wildcard type argument in a method invocation
}
