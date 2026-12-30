/*
 * @test
 * @summary JLS 7.7: a module name consists of one or more Java identifiers
 *          separated by "." tokens; a keyword cannot be a name component.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
