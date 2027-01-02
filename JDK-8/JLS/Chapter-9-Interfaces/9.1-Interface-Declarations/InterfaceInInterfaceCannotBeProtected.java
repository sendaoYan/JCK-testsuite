/*
 * @test
 * @summary JLS 9.1.1 (Java SE 8): the protected access modifier pertains only
 *          to member interfaces directly enclosed by a class declaration; a
 *          member interface of an interface is implicitly public.
 * @compile/fail/ref=InterfaceInInterfaceCannotBeProtected.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInInterfaceCannotBeProtected.java
 */

interface InterfaceInInterfaceCannotBeProtected {
    protected interface J {}   // error: illegal combination of modifiers
}
