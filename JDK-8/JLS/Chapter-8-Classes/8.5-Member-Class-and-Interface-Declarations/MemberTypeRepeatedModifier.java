/*
 * @test
 * @summary JLS 8.5 (Java SE 8): it is a compile-time error if the same keyword
 *          appears more than once as a modifier for a member type declaration.
 * @compile/fail/ref=MemberTypeRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MemberTypeRepeatedModifier.java
 */

class MemberTypeRepeatedModifier {
    static static class Y {}   // error: repeated modifier
}
