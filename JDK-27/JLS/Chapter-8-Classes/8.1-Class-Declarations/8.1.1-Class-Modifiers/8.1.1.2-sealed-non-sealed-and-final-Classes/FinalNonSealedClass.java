/*
 * @test
 * @summary JLS 8.1.1.2: a class may not be declared both final and non-sealed.
 * @compile/fail/ref=FinalNonSealedClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FinalNonSealedClass.java
 */
final non-sealed class FinalNonSealedClass {}   // error: illegal combination of modifiers
