/*
 * @test
 * @summary JLS 9.1.4: it is a compile-time error if the declaration of a
 *          sealed interface lacks a permits clause and has no permitted direct
 *          subclasses or subinterfaces.
 * @compile/fail/ref=SealedInterfaceNoPermittedSubtype.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedInterfaceNoPermittedSubtype.java
 */

sealed interface SealedInterfaceNoPermittedSubtype {}
