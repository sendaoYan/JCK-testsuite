/*
 * @test
 * @summary JLS 9.1.4: it is a compile-time error if an interface declaration
 *          has a permits clause but no sealed modifier.
 * @compile/fail/ref=InterfacePermitsWithoutSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfacePermitsWithoutSealed.java
 */

interface InterfacePermitsWithoutSealed permits C {}

class C implements InterfacePermitsWithoutSealed {}
