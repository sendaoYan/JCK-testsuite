/*
 * @test
 * @summary JLS 9.5 (Java SE 8): it is a compile-time error if a member type
 *          declaration in an interface has the modifier private.
 * @compile/fail/ref=InterfaceMemberTypeCannotBePrivate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberTypeCannotBePrivate.java
 */

interface InterfaceMemberTypeCannotBePrivate {
    private class C {}   // error: illegal combination of modifiers public, private
}
