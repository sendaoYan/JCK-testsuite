/*
 * @test
 * @summary JLS 15.14.2 (Java SE 8): the result of the postfix expression must
 *          be a variable of a type convertible to a numeric type; String is
 *          not, so s++ is a compile-time error.
 * @compile/fail/ref=PostfixIncrementString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementString.java
 */

class PostfixIncrementString {
    void m() {
        String s = "a";
        s++;
    }
}
