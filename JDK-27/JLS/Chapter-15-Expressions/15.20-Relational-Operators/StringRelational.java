/*
 * @test
 * @summary JLS 15.20.1: each operand of a numerical comparison operator must
 *          be convertible to a primitive numeric type; String operands are a
 *          compile-time error.
 * @compile/fail/ref=StringRelational.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringRelational.java
 */

class StringRelational {
    boolean m() { return "a" < "b"; }
}
