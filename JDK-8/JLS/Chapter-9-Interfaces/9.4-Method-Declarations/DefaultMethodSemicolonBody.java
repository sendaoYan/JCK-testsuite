/*
 * @test
 * @summary JLS 9.4.3 (Java SE 8): it is a compile-time error if an interface
 *          method declaration is default and has a semicolon for its body.
 * @compile/fail/ref=DefaultMethodSemicolonBody.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultMethodSemicolonBody.java
 */

interface DefaultMethodSemicolonBody {
    default void m();   // error: method must have a body
}
