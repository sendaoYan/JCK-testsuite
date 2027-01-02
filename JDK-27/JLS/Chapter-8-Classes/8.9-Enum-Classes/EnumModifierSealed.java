/*
 * @test
 * @summary JLS 8.9: it is a compile-time error if an enum declaration has the
 *          modifier sealed.
 * @compile/fail/ref=EnumModifierSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumModifierSealed.java
 */
sealed enum EnumModifierSealed { A }   // error: modifier sealed not allowed here
