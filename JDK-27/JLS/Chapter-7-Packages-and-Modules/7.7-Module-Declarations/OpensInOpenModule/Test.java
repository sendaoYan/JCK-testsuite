/*
 * @test
 * @summary JLS 7.7.2: it is a compile-time error if an opens directive appears
 *          in the declaration of an open module.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
