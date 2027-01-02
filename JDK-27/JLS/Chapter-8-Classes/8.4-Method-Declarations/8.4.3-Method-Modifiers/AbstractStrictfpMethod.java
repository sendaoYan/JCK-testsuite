/*
 * @test
 * @summary JLS 8.4.3: it is a compile-time error if a method declaration that
 *          contains the keyword abstract also contains the keyword strictfp.
 * @compile/fail/ref=AbstractStrictfpMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractStrictfpMethod.java
 */
abstract class AbstractStrictfpMethod {
    abstract strictfp void m();   // error: illegal combination of modifiers
}
