/*
 * @test
 * @summary JLS 5.3 (Java SE 8): neither strict nor loose invocation contexts
 *          allow narrowing primitive conversions, so passing a double to an
 *          int parameter is a compile-time error.
 * @compile/fail/ref=InvocationDoubleToIntNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InvocationDoubleToIntNegative.java
 */

class InvocationDoubleToIntNegative {
    static void take(int x) { }

    void m() {
        take(1.5);   // error: double cannot be converted to int
    }
}
