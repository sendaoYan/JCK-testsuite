/*
 * @test
 * @summary JLS 8.4.3 (Java SE 8): a method declaration that contains the keyword abstract
 *          may not also contain private, static, final, native, strictfp, or
 *          synchronized.
 * @compile/fail/ref=AbstractWithStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractWithStatic.java
 */

abstract class AbstractWithStatic {
    abstract static void m();   // error: illegal combination of modifiers
}
