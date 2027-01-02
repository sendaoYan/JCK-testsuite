/*
 * @test
 * @summary JLS 7.5 (Java SE 8): import declarations affect only the compilation
 *          unit that contains them; an import in p/A.java is not visible in
 *          another compilation unit p/B.java of the same package.
 * @compile/fail/ref=B.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/A.java B.java
 */

package p;

class B {
    List l;   // error: java.util.List is not imported in this compilation unit
}
