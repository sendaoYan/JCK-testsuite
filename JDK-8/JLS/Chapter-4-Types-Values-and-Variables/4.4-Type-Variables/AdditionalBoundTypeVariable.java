/*
 * @test
 * @summary JLS 4.4 (Java SE 8): a type bound consists of a single type
 *          variable or a class/interface type possibly followed by interface
 *          types; it is a compile-time error if any additional bound is a
 *          type variable.
 * @compile/fail/ref=AdditionalBoundTypeVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AdditionalBoundTypeVariable.java
 */

interface I {}

class AdditionalBoundTypeVariable {
    <T extends I & U, U> void m() {}
}
