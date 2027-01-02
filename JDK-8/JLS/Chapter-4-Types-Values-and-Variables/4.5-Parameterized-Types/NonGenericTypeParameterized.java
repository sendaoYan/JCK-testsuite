/*
 * @test
 * @summary JLS 4.5 (Java SE 8): a parameterized type C<T1,...,Tn> requires C
 *          to be the name of a generic type; applying type arguments to a
 *          non-generic class is a compile-time error.
 * @compile/fail/ref=NonGenericTypeParameterized.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonGenericTypeParameterized.java
 */

class Plain {}

class NonGenericTypeParameterized {
    Plain<String> p;
}
