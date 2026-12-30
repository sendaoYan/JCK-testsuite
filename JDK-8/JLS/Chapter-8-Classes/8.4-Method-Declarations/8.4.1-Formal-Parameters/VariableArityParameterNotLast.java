/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): at most one variable arity parameter is permitted, and it
 *          must appear only in the last position of the parameter list.
 * @compile/fail/ref=VariableArityParameterNotLast.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VariableArityParameterNotLast.java
 */

class VariableArityParameterNotLast {
    void m(int... xs, int y) {}   // error: varargs parameter must be last
}
