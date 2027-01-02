/*
 * @test
 * @summary JLS 8.9 (Java SE 8): it is a compile-time error if an enum
 *          declaration has the modifier abstract.
 * @compile/fail/ref=EnumModifierAbstract.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumModifierAbstract.java
 */

abstract enum EnumModifierAbstract { A }   // error: modifier abstract not allowed here
