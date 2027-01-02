/*
 * @test
 * @summary JLS 15.10.3: the array reference expression of an array access
 *          must have an array type; indexing an int is a compile-time error.
 * @compile/fail/ref=ArrayIndexOnNonArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayIndexOnNonArray.java
 */

class ArrayIndexOnNonArray {
    int m() { int x = 5; return x[0]; }
}
