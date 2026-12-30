/*
 * @test
 * @summary JLS 7.7.2: it is a compile-time error if the package specified by an
 *          exports directive is not declared by a compilation unit associated
 *          with the current module.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
