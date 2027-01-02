/*
 * @test
 * @summary JLS 18.3 / 18.3.1 (Java SE 8): with an intersection bound
 *          T extends Number & Comparable<T>, incorporation yields
 *          String <: Number and String <: Comparable<T>; String <: Number is
 *          false, so the invocation of the generic method is not applicable.
 * @compile/fail/ref=IntersectionComplementaryBoundsFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionComplementaryBoundsFail.java
 */

class IntersectionComplementaryBoundsFail {
    static <T extends Number & Comparable<T>> T f(T x) { return x; }

    void m() {
        f("s");   // error: incompatible upper/lower bounds
    }
}
