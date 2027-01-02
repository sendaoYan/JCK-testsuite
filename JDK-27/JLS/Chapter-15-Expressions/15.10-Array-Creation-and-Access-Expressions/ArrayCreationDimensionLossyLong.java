/*
 * @test
 * @summary JLS 15.10.1: after unary numeric promotion a dimension expression
 *          must have type int; a long dimension expression is a compile-time
 *          error.
 * @compile/fail/ref=ArrayCreationDimensionLossyLong.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayCreationDimensionLossyLong.java
 */

class ArrayCreationDimensionLossyLong {
    Object m() { return new int[1L]; }
}
