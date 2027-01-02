/*
 * @test
 * @summary JLS 7.3: a modular compilation unit consists of a module
 *          declaration optionally preceded by import declarations; it cannot
 *          contain a top level class declaration.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java
 */
