/*
 * @test
 * @summary JLS 18.5.1: during applicability inference a declared upper bound
 *          T extends Number and lower bounds String <: alpha are incompatible,
 *          so the generic method is not applicable.
 * @compile/fail/ref=UpperBoundIncompatibleArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UpperBoundIncompatibleArguments.java
 */

class UpperBoundIncompatibleArguments {
    static <T extends Number> T first(T a, T b) { return a; }

    void test() {
        first("a", "b");
    }
}
