/*
 * @test
 * @summary JLS 8.9 (Java SE 8): it is a compile-time error if the same keyword
 *          appears more than once as a modifier for an enum declaration.
 * @compile/fail/ref=EnumRepeatedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumRepeatedModifier.java
 */

public public enum EnumRepeatedModifier { A }   // error: repeated modifier
