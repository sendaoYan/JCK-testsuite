/*
 * @test
 * @summary JLS 8.1.5: each InterfaceType in an implements clause must name an
 *          accessible interface; a package-access interface in another package
 *          is not accessible.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US pkg/Hidden.java app/Y.java
 */
