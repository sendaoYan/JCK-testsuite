/*
 * @test
 * @summary JLS 15.8.5 (Java SE 8): the decimal literals 2147483648 and
 *          9223372036854775808L are legal only as the immediate operand of
 *          the unary minus operator; -(2147483648) and
 *          -(9223372036854775808L) are compile-time errors.
 * @compile/fail/ref=ParenthesizedNegativeLiteral.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ParenthesizedNegativeLiteral.java
 */

class ParenthesizedNegativeLiteral {
    int i = -(2147483648);                 // error: integer number too large
    long l = -(9223372036854775808L);      // error: integer number too large
}
