/*
 * @test
 * @summary JLS 8.1.2: it is a compile-time error if a type variable in a class's
 *          type parameter section depends on itself, directly or indirectly.
 * @compile/fail/ref=TypeVariableDependsOnItself.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeVariableDependsOnItself.java
 */

// Indirect self-dependence: T depends on S (T extends S) and S depends on T.
class TypeVariableDependsOnItself<T extends S, S extends T> {}   // error: cyclic type variable bound
