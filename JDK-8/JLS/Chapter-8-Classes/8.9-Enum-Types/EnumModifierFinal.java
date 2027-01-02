/*
 * @test
 * @summary JLS 8.9 (Java SE 8): it is a compile-time error if an enum
 *          declaration has the modifier final.
 * @compile/fail/ref=EnumModifierFinal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumModifierFinal.java
 */

final enum EnumModifierFinal { A }   // error: modifier final not allowed here
