/*
 * @test
 * @summary JLS 9.1.2 (Java SE 8): it is a compile-time error if a type
 *          variable in an interface's type parameter section depends on
 *          itself (the type parameter bound refers to the type variable).
 * @compile/fail/ref=GenericInterfaceTypeParameterSelfDependent.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GenericInterfaceTypeParameterSelfDependent.java
 */

interface GenericInterfaceTypeParameterSelfDependent<T extends T> {}   // error: cyclic inheritance
