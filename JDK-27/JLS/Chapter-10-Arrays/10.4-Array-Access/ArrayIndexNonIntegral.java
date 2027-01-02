/*
 * @test
 * @summary JLS 10.4: arrays must be indexed by int values; short, byte, and
 *          char values are promoted to int, but float, double, and boolean
 *          index expressions are compile-time errors.
 * @compile/fail/ref=ArrayIndexNonIntegral.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayIndexNonIntegral.java
 */
class ArrayIndexNonIntegral {
    void m(int[] a) {
        int x = a[1.0f];   // error: possible loss of precision
        int y = a[true];   // error: incompatible types
        int z = a[1.0];    // error: possible loss of precision
    }
}
