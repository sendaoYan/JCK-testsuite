/*
 * @test
 * @summary JLS 8.1.1.2: a class may not be declared both sealed and non-sealed.
 * @compile/fail/ref=SealedNonSealedClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedNonSealedClass.java
 */
sealed non-sealed class SealedNonSealedClass {}   // error: illegal combination of modifiers
