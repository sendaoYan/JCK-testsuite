/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a type imported by a single-type-
 *          import declaration is limited to the compilation unit in which the
 *          import declaration appears; another compilation unit of the same
 *          package does not see the import.
 * @compile A.java
 * @compile/fail/ref=B.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US B.java
 */

package imp2;

class B {
    List<String> l;
}
