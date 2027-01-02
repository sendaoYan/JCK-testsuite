/*
 * @test
 * @summary JLS 9.5 (Java SE 8): it is a compile-time error if the same keyword
 *          appears more than once as a modifier for a member type declaration
 *          in an interface.
 * @compile/fail/ref=InterfaceMemberTypeRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMemberTypeRepeatedModifier.java
 */

interface InterfaceMemberTypeRepeatedModifier {
    public public class C {}   // error: repeated modifier
}
