/*
 * @test
 * @summary JLS 18.4 (Java SE 8): if resolution of an inference variable based
 *          on the bounds produces a bound set containing false, resolution
 *          fails and the invocation is a compile-time error; pick(1, "x")
 *          requires the inferred type to be a subtype of both Integer and
 *          String, which is not possible, so assigning the result to Number
 *          fails.
 * @compile/fail/ref=ResolutionLubIncompatibleFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ResolutionLubIncompatibleFail.java
 */

class ResolutionLubIncompatibleFail {
    static <T> T pick(T a, T b) { return a; }

    void m() {
        Number n = pick(1, "x");   // error: incompatible upper/lower bounds
    }
}
