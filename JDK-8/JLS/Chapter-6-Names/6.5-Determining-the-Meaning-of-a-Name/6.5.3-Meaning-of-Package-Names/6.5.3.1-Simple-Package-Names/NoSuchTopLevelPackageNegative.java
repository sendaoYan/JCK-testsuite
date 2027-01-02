/*
 * @test
 * @summary JLS 6.5.3.1 (Java SE 8): if no top level package of that name is in
 *          scope, a compile-time error occurs.
 * @compile/fail/ref=NoSuchTopLevelPackageNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoSuchTopLevelPackageNegative.java
 */

class NoSuchTopLevelPackageNegative {
    nosuchpkg.C c;
}
