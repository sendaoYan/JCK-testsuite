/*
 * @test
 * @summary JLS 10.3 / 15.10.1: an array creation expression must supply an
 *          array dimension; omitting it is a compile-time error.
 * @compile/fail/ref=ArrayDimensionMissing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayDimensionMissing.java
 */

class ArrayDimensionMissing {
    int[] m() {
        return new int[];   // error: array dimension missing
    }
}
