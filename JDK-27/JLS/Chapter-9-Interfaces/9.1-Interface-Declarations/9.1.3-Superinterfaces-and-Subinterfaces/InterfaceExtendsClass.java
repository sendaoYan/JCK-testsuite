/*
 * @test
 * @summary JLS 9.1.3: each InterfaceType in an extends clause must name an
 *          interface; naming a class is a compile-time error.
 * @compile/fail/ref=InterfaceExtendsClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceExtendsClass.java
 */

interface InterfaceExtendsClass extends Object {}
