/*
 * @test
 * @summary JLS 7.7.3: it is a compile-time error if a uses directive specifies
 *          an enum class.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
