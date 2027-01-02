/*
 * @test
 * @summary JLS 5.3 (Java SE 8): it is a compile-time error if the chain of
 *          conversions in an invocation context contains two parameterized
 *          types that are not in the subtype relation.
 * @compile/fail/ref=InvocationParameterizedChainNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InvocationParameterizedChainNegative.java
 */

class InvocationParameterizedChainNegative {
    static void take(Comparable<String> c) { }

    void m() {
        Comparable<Integer> ci = Integer.valueOf(1);
        take(ci);   // Comparable<Integer> -> Comparable -> Comparable<String> is not allowed
    }
}
