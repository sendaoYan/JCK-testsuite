/*
 * @test
 * @summary JLS 9.1.1: it is a compile-time error if an interface declaration
 *          has more than one of the access modifiers public, protected, private.
 * @compile/fail/ref=InterfaceMultipleAccessModifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMultipleAccessModifiers.java
 */

public private interface InterfaceMultipleAccessModifiers {}
