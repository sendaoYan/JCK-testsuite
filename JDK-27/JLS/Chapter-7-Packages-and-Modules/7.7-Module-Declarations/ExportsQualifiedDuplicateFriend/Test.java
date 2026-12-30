/*
 * @test
 * @summary JLS 7.7.2: it is a compile-time error if the to clause of a given
 *          exports directive specifies the same module name more than once.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
