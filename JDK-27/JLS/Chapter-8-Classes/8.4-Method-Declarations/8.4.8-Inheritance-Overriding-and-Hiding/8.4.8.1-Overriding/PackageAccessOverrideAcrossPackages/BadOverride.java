/*
 * @test
 * @summary JLS 8.4.8.1 / 8.4.8.3: a public method inherited from a superclass in
 *          another package cannot be overridden with weaker (package) access.
 * @compile/fail/ref=BadOverride.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US a/A.java BadOverride.java
 */
package b;

public class BadOverride extends a.A {
    void m() { }   // error: attempting to assign weaker access privileges; was public
}
