/*
 * @test
 * @summary JLS 8.8.3: strictfp is not an allowed modifier for a constructor
 *          declaration.
 * @compile/fail/ref=StrictfpConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StrictfpConstructor.java
 */
class StrictfpConstructor {
    strictfp StrictfpConstructor() {}   // error: modifier strictfp not allowed here
}
