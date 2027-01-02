/*
 * @test
 * @summary JLS 16.1.1 / 16.2.7 (Example 16-2): a condition that is not a
 *          constant expression is not known to be true, so a variable assigned
 *          only in the then-branch of an if without else is not definitely
 *          assigned after the statement.
 * @compile/fail/ref=NonConstantConditionNotDAFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonConstantConditionNotDAFail.java
 */

class NonConstantConditionNotDAFail {
    int m() {
        int k;
        int n = 5;
        if (n > 2) {
            k = 3;
        }
        return k;   // error: variable k might not have been initialized
    }
}
