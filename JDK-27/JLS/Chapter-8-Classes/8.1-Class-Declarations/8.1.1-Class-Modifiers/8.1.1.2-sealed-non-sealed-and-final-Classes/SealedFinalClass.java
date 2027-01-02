/*
 * @test
 * @summary JLS 8.1.1.2: a class may not be declared both sealed and final.
 * @compile/fail/ref=SealedFinalClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedFinalClass.java
 */
sealed final class SealedFinalClass {}   // error: illegal combination of modifiers
