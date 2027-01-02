/*
 * @test
 * @summary JLS 16.2.1: an empty statement does not change definite assignment;
 *          a variable unassigned before an empty statement is still unassigned
 *          after it.
 * @compile/fail/ref=EmptyStatementUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EmptyStatementUnassignedFail.java
 */

class EmptyStatementUnassignedFail {
    int m() {
        int x;
        ;
        return x;   // error: variable x might not have been initialized
    }
}
