/*
 * @test
 * @summary JLS 7.7.1: the modules read by the current module determine which
 *          ordinary compilation units are visible to it; a module that does
 *          not require java.sql cannot access java.sql types from its method
 *          bodies.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/Main.java
 */
