/*
 * @test
 * @summary JLS 8.8.10 (Example 8.8.10-1): a public class with only a
 *          package-access constructor can be instantiated only within the
 *          package in which it is declared; an attempt from another package is
 *          a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US just/PackageOnly.java other/Use.java
 */
