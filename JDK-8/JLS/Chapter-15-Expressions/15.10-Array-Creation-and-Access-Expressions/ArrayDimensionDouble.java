/*
 * @test
 * @summary JLS 15.10.1 (Java SE 8): each dimension expression undergoes unary
 *          numeric promotion and "The promoted type must be int, or a
 *          compile-time error occurs."  A double dimension expression is
 *          promoted to double.
 * @compile/fail/ref=ArrayDimensionDouble.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayDimensionDouble.java
 */

class ArrayDimensionDouble {
    int[] a = new int[1.0];   // error: incompatible types: possible lossy conversion from double to int
}
