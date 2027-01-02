/*
 * @test
 * @summary JLS 15.10.1 (Java SE 8): each dimension expression undergoes unary
 *          numeric promotion and "The promoted type must be int, or a
 *          compile-time error occurs."  A long dimension expression is
 *          promoted to long.
 * @compile/fail/ref=ArrayDimensionLong.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayDimensionLong.java
 */

class ArrayDimensionLong {
    int[] a = new int[1L];   // error: incompatible types: possible lossy conversion from long to int
}
