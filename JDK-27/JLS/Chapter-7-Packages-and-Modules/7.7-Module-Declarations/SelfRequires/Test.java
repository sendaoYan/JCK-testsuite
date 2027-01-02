/*
 * @test
 * @summary JLS 7.7.1: it is a compile-time error if resolution fails because
 *          the current module directly expresses a dependence on itself
 *          (ms requires ms).
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ms/module-info.java
 */
