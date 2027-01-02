/*
 * @test
 * @summary JLS 15.9 (Java SE 8): "If TypeArguments is present immediately
 *          after new, or immediately before (, then it is a compile-time
 *          error if any of the type arguments are wildcards (§4.5.1)."
 * @compile/fail/ref=WildcardTypeArgumentBeforeParen.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTypeArgumentBeforeParen.java
 */

class WildcardTypeArgumentBeforeParen {
    Object o = new java.util.ArrayList<? extends String>();   // error: wildcard type argument before (
}
