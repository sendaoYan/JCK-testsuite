/*
 * @test
 * @summary JLS 7.7.1: it is a compile-time error if more than one requires
 *          directive in a module declaration specifies the same module name.
 * @compile/fail/ref=Test.out -XDrawDiagnostics m/module-info.java
 */
