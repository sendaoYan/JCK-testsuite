/*
 * @test
 * @summary JLS 7.7.2: it is a compile-time error if more than one exports
 *          directive in a module declaration specifies the same package name.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
