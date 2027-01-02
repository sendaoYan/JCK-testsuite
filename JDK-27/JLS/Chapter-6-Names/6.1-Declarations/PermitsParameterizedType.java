/*
 * @test
 * @summary JLS 6.1: a permits clause is a non-generic context, so a reference
 *          to the generic class Box denotes the class Box itself; writing a
 *          parameterized type Box<String> in the permits clause is a
 *          compile-time error.
 * @compile/fail/ref=PermitsParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PermitsParameterizedType.java
 */

class Box<T> {}
sealed interface S permits Box<String> {}
