/*
 * @test
 * @summary JLS 9.1.2: it is a compile-time error if a type variable in an
 *          interface's type parameter section depends on itself.
 * @compile/fail/ref=InterfaceCyclicTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceCyclicTypeParameter.java
 */

interface InterfaceCyclicTypeParameter<T extends U, U extends T> {}
