/*
 * @test
 * @summary JLS 15.14.2 / 15.14.3 / 15.15.1 / 15.15.2: the operand of ++/-- must
 *          be a variable that is not final (the operator assigns it a new
 *          value), and the result of ++/-- is a value rather than a variable,
 *          so it cannot itself be incremented.
 * @compile/fail/ref=IncrementDecrementInvalid.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncrementDecrementInvalid.java
 */

class IncrementDecrementInvalid {
    void m() {
        final int f = 1;
        f++;              // error: cannot assign a value to final variable f
        String s = "a";
        s++;              // error: bad operand type String for unary operator '++'
        int x = 1;
        (x++)++;          // error: unexpected type; required: variable; found: value
    }
}
