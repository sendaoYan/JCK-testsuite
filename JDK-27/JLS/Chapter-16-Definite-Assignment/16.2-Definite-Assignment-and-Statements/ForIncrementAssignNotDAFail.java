/*
 * @test
 * @summary JLS 16.2.12 / 16.2.12.2: the incrementation part of a for statement
 *          is not known to execute before the statement completes, so a
 *          variable assigned only in the incrementation part is not definitely
 *          assigned after the for statement.
 * @compile/fail/ref=ForIncrementAssignNotDAFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForIncrementAssignNotDAFail.java
 */

class ForIncrementAssignNotDAFail {
    int m() {
        int x;
        for (int i = 0; i < 2; x = 1) {
        }
        return x;   // error: variable x might not have been initialized
    }
}
