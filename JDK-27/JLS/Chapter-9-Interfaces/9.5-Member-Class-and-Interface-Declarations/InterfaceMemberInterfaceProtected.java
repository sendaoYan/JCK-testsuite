/*
 * @test
 * @summary JLS 9.5: it is a compile-time error if a member interface declaration
 *          in an interface has the modifier protected.
 * @compile/fail/ref=InterfaceMemberInterfaceProtected.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberInterfaceProtected.java
 */

interface InterfaceMemberInterfaceProtected {
    protected interface J {}
}
