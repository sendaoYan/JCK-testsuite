/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): if S is an interface type and T is a final
 *          class type, then T must implement S (and for a parameterized S there
 *          must exist a supertype X of T that is an invocation of the same
 *          generic declaration, not provably distinct from S).
 * @compile/fail/ref=InterfaceToFinalClassCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceToFinalClassCastNegative.java
 */

class InterfaceToFinalClassCastNegative {
    void nonParameterized(Runnable r) {
        String a = (String) r;              // String (final) does not implement Runnable
    }

    void parameterized(Comparable<Integer> ci) {
        String b = (String) ci;             // String implements Comparable<String>, not Comparable<Integer>
    }
}
