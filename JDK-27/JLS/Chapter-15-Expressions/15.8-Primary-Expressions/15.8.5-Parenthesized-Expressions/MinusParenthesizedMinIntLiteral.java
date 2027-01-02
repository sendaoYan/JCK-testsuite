/*
 * @test
 * @summary JLS 15.8.5/3.10.1: the decimal literal 2147483648 may only appear
 *          as the operand of unary minus; when parentheses separate it from
 *          the unary minus, -(2147483648), it is a compile-time error.
 * @compile/fail/ref=MinusParenthesizedMinIntLiteral.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MinusParenthesizedMinIntLiteral.java
 */

class MinusParenthesizedMinIntLiteral {
    int m = -(2147483648);
}
