/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor cannot be declared strictfp.
 * @compile/fail/ref=StrictfpConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StrictfpConstructor.java
 */

class StrictfpConstructor {
    strictfp StrictfpConstructor() {}   // error: modifier strictfp not allowed here
}
