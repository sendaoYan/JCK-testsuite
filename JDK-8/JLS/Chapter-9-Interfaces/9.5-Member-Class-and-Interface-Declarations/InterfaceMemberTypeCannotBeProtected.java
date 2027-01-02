/*
 * @test
 * @summary JLS 9.5 (Java SE 8): it is a compile-time error if a member type
 *          declaration in an interface has the modifier protected.
 * @compile/fail/ref=InterfaceMemberTypeCannotBeProtected.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberTypeCannotBeProtected.java
 */

interface InterfaceMemberTypeCannotBeProtected {
    protected class C {}   // error: illegal combination of modifiers public, protected
}
