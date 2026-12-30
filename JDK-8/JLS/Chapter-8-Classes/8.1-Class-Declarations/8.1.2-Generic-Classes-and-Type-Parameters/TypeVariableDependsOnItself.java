/*
 * @test
 * @summary JLS 8.1.2 (Java SE 8): it is a compile-time error if a type variable in a class's
 *          type parameter section depends on itself.
 * @compile/fail/ref=TypeVariableDependsOnItself.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeVariableDependsOnItself.java
 */
class TypeVariableDependsOnItself<T extends T> { }   // error: cyclic inheritance involving T
