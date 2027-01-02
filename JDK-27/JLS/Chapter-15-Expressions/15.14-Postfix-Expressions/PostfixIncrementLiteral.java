/*
 * @test
 * @summary JLS 15.14.2: the operand of ++ must be a variable whose type is
 *          convertible to a numeric type; a String literal is a value, not a
 *          variable, so "s"++ is a compile-time error.
 * @compile/fail/ref=PostfixIncrementLiteral.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementLiteral.java
 */

class PostfixIncrementLiteral {
    void m() {
        "s"++;
    }
}
