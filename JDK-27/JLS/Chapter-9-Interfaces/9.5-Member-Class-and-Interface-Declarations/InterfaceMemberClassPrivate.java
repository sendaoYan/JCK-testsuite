/*
 * @test
 * @summary JLS 9.5: it is a compile-time error if a member class declaration in
 *          an interface has the modifier private.
 * @compile/fail/ref=InterfaceMemberClassPrivate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberClassPrivate.java
 */

interface InterfaceMemberClassPrivate {
    private class C {}
}
