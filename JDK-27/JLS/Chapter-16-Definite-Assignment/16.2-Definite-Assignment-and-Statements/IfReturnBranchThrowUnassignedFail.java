/*
 * @test
 * @summary JLS 16.2.13 / 16.2.7: a variable is vacuously assigned after a
 *          return statement, but an if without else still requires it to be
 *          assigned after the condition when false; so a variable assigned
 *          only in a then-branch that returns is not definitely assigned at
 *          the following throw statement.
 * @compile/fail/ref=IfReturnBranchThrowUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IfReturnBranchThrowUnassignedFail.java
 */

class IfReturnBranchThrowUnassignedFail {
    int m(boolean b) {
        int x;
        if (b) {
            x = 1;
            return x;
        }
        throw new RuntimeException("" + x);   // error: variable x might not have been initialized
    }
}
