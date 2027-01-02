/*
 * @test
 * @summary JLS 18.2 (Java SE 8): a declared type-parameter bound (T extends
 *          Number) is a bound constraint on inference; an argument type that
 *          does not satisfy the bound makes the invocation a compile-time error.
 * @compile/fail/ref=BoundTypeParameterInferenceFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BoundTypeParameterInferenceFail.java
 */

class BoundTypeParameterInferenceFail {
    static <T extends Number> T first(T a, T b) { return a; }

    void x() {
        Object o = first(1, "x");   // error: String is not within the bound Number
    }
}
