/*
 * @test
 * @summary JLS 8.1.6: it is a compile-time error if the declaration of a sealed
 *          class lacks a permits clause and the class has no permitted direct
 *          subclasses.
 * @compile/fail/ref=SealedClassWithoutSubclasses.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedClassWithoutSubclasses.java
 */

sealed class SealedClassWithoutSubclasses {}   // error: sealed class must have subclasses
