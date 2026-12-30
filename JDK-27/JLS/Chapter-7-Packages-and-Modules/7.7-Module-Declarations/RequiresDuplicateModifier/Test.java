/*
 * @test
 * @summary JLS 7.7.1: it is a compile-time error if the same modifier appears
 *          more than once following the requires keyword.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
