/*
 * @test
 * @summary JLS 15.18.1: if neither operand of + is of type String, the
 *          operator is numeric addition; null + null has no applicable
 *          operation and is a compile-time error.
 * @compile/fail/ref=NullPlusNull.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NullPlusNull.java
 */

class NullPlusNull {
    Object m() { return null + null; }
}
