/*
 * @test
 * @summary JLS 9.4.3 (Java SE 8): it is a compile-time error if an interface
 *          method declaration is static and has a semicolon for its body.
 * @compile/fail/ref=StaticMethodSemicolonBody.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodSemicolonBody.java
 */

interface StaticMethodSemicolonBody {
    static void m();   // error: method must have a body
}
