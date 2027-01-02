/*
 * @test
 * @summary JLS 8.1.4: the ClassType in an extends clause must name an accessible
 *          class; a package-access class in another package is not accessible.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US pkg/PackagePrivateBase.java app/X.java
 */
