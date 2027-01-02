/*
 * @test
 * @summary JLS 9.1.3 (Java SE 8): an InterfaceType in the extends clause of an
 *          interface must be well-formed; a wildcard type argument is not
 *          allowed in a superinterface clause.
 * @compile/fail/ref=InterfaceExtendsWildcard.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceExtendsWildcard.java
 */

interface J<T> {}
interface InterfaceExtendsWildcard extends J<?> {}   // error: wildcard not allowed here
