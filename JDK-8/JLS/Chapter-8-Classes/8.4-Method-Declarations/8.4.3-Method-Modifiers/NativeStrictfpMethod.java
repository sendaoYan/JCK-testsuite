/*
 * @test
 * @summary JLS 8.4.3 (Java SE 8): it is a compile-time error if a method
 *          declaration that contains the keyword native also contains strictfp.
 * @compile/fail/ref=NativeStrictfpMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NativeStrictfpMethod.java
 */
class NativeStrictfpMethod {
    native strictfp void m();   // error: illegal combination of modifiers
}
