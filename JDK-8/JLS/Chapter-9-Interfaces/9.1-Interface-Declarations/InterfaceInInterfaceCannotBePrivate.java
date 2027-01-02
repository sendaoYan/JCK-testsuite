/*
 * @test
 * @summary JLS 9.1.1 (Java SE 8): the private access modifier pertains only to
 *          member interfaces directly enclosed by a class declaration; a
 *          member interface of an interface is implicitly public.
 * @compile/fail/ref=InterfaceInInterfaceCannotBePrivate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInInterfaceCannotBePrivate.java
 */

interface InterfaceInInterfaceCannotBePrivate {
    private interface J {}   // error: illegal combination of modifiers
}
