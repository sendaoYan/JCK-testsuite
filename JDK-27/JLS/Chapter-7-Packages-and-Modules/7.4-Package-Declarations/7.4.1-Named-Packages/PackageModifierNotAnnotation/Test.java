/*
 * @test
 * @summary JLS 7.4.1: PackageModifier is Annotation; a Java modifier such as
 *          public is not permitted on a package declaration.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/package-info.java
 */
