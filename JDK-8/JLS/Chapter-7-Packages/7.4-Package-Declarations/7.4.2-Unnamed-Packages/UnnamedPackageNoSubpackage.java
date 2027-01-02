/*
 * @test
 * @summary JLS 7.4.2 (Java SE 8): an unnamed package cannot have subpackages;
 *          a type declared in the top-level package sub is not a member of the
 *          unnamed package, so it cannot be named by its simple name C from a
 *          compilation unit in the unnamed package.
 * @compile/fail/ref=UnnamedPackageNoSubpackage.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US sub/C.java UnnamedPackageNoSubpackage.java
 */

class UnnamedPackageNoSubpackage {
    C c;   // error: C is not in the unnamed package; write sub.C
}
