/*
 * @test
 * @summary JLS 7.6: if and only if packages are stored in a file system, the
 *          host system may enforce the restriction that a public class must
 *          be found in a file whose name matches the class name; javac
 *          enforces this host-dependent restriction.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Misnamed.java
 */
