/*
 * @test
 * @summary JLS 15.15.3 (Java SE 8): the type of the operand of unary + must be
 *          convertible to a primitive numeric type; the null type is not, so
 *          +null is a compile-time error.
 * @compile/fail/ref=UnaryPlusNull.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryPlusNull.java
 */

class UnaryPlusNull {
    int m() { return +null; }
}
