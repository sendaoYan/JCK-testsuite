/*
 * @test
 * @summary JLS 8.1.6: when a sealed class lacks a permits clause, only direct
 *          subclasses declared in the same compilation unit are permitted; a
 *          subclass declared in another compilation unit is a compile-time error.
 * @compile/fail/ref=SealedPermitsInferredOtherUnit.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedPermitsInferred.java SealedPermitsInferredOtherUnit.java
 */
class SealedPermitsInferredOtherUnit extends Shape {}   // error: not listed in permits clause
