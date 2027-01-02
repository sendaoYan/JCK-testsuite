/*
 * @test
 * @summary JLS 8.9: it is a compile-time error if an enum declaration has the
 *          modifier non-sealed.
 * @compile/fail/ref=EnumModifierNonSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumModifierNonSealed.java
 */
non-sealed enum EnumModifierNonSealed { A }   // error: modifier non-sealed not allowed here
