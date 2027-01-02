/*
 * @test
 * @summary JLS 8.9: it is a compile-time error if the same keyword appears more
 *          than once as a modifier for an enum declaration.
 * @compile/fail/ref=EnumDuplicatePublicModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumDuplicatePublicModifier.java
 */
public public enum EnumDuplicatePublicModifier { A }   // error: repeated modifier
