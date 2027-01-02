/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): it is a compile-time error to use mixed array
 *          notation for a variable arity parameter.
 * @compile/fail/ref=VariableArityMixedArrayNotation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VariableArityMixedArrayNotation.java
 */
class VariableArityMixedArrayNotation {
    void m(int... xs[]) { }   // error: varargs and old array syntax cannot be mixed
}
