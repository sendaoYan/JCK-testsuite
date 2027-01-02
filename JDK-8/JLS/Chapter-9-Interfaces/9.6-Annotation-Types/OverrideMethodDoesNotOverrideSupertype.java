/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): if a method declaration is annotated with
 *          Override but the method does not override or implement a method
 *          declared in a supertype, or is not override-equivalent to a public
 *          method of Object, a compile-time error occurs.
 * @compile/fail/ref=OverrideMethodDoesNotOverrideSupertype.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideMethodDoesNotOverrideSupertype.java
 */

class OverrideMethodDoesNotOverrideSupertype {
    @Override void m() {}   // error: method does not override or implement a method from a supertype
}
