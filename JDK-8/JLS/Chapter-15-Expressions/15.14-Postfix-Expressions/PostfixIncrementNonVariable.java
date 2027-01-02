/*
 * @test
 * @summary JLS 15.14.2 (Java SE 8): the result of the postfix expression must
 *          be a variable; a literal is a value, so 4++ is a compile-time error.
 * @compile/fail/ref=PostfixIncrementNonVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementNonVariable.java
 */

class PostfixIncrementNonVariable {
    void m() {
        int x = 4++;
    }
}
