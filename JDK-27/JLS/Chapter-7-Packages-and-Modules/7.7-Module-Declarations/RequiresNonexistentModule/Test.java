/*
 * @test
 * @summary JLS 7.7.1: it is a compile-time error if resolution fails; a requires
 *          directive naming a module that is not observable is such a failure.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
