/*
 * @test
 * @summary JLS 8.5 (Java SE 8): it is a compile-time error to refer by its simple
 *          name to a member type inherited ambiguously from two superinterfaces.
 * @compile/fail/ref=MemberTypeAmbiguousInheritance.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MemberTypeAmbiguousInheritance.java
 */

interface AmbA { class C {} }

interface AmbB { class C {} }

interface MemberTypeAmbiguousInheritance extends AmbA, AmbB {
    C m();   // error: reference to C is ambiguous
}
