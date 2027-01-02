/*
 * @test
 * @summary JLS 9.1.3: if an InterfaceType has type arguments, none of them may
 *          be wildcard type arguments.
 * @compile/fail/ref=InterfaceExtendsWildcard.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceExtendsWildcard.java
 */

interface InterfaceExtendsWildcard extends java.util.List<?> {}
