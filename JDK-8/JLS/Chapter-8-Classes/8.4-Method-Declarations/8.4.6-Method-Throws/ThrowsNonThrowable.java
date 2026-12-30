/*
 * @test
 * @summary JLS 8.4.6 (Java SE 8): it is a compile-time error if a named class type listed in
 *          a throws clause is not a subtype of Throwable.
 * @compile/fail/ref=ThrowsNonThrowable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowsNonThrowable.java
 */

class ThrowsNonThrowable {
    void m() throws String {}   // error: incompatible types
}
