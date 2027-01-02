/*
 * @test
 * @summary JLS 9.1.1: it is a compile-time error if an interface declaration
 *          has both the sealed and non-sealed modifiers.
 * @compile/fail/ref=InterfaceSealedAndNonSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceSealedAndNonSealed.java
 */

sealed non-sealed interface InterfaceSealedAndNonSealed {}
