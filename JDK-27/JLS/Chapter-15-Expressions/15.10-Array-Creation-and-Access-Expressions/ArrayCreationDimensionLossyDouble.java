/*
 * @test
 * @summary JLS 15.10.1: each dimension expression must be convertible to an
 *          integral type; a double dimension expression is a compile-time
 *          error.
 * @compile/fail/ref=ArrayCreationDimensionLossyDouble.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayCreationDimensionLossyDouble.java
 */

class ArrayCreationDimensionLossyDouble {
    Object m() { return new int[1.5]; }
}
