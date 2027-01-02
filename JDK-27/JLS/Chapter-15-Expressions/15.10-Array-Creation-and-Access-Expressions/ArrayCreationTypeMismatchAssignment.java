/*
 * @test
 * @summary JLS 15.10.1: the type of new double[3][3][] is double[][][]; a
 *          creation expression without initializer keeps all brackets, so
 *          assigning new int[3][0] (type int[][]) to an int is a compile-time
 *          error.
 * @compile/fail/ref=ArrayCreationTypeMismatchAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayCreationTypeMismatchAssignment.java
 */

class ArrayCreationTypeMismatchAssignment {
    int m() { return new int[3][0]; }
}
