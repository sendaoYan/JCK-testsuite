/*
 * @test
 * @summary JLS 15.26.2/15.14.2: the operand of ++ must be a variable; the
 *          result of x++ is a value, not a variable, so (x++)++ is a
 *          compile-time error.
 * @compile/fail/ref=PostfixIncrementNotVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementNotVariable.java
 */

class PostfixIncrementNotVariable {
    void m(int x) {
        int y = (x++)++;
    }
}
