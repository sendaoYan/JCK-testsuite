/*
 * @test
 * @summary JLS 16.1.10 (Java SE 8): each operand of a relational or equality
 *          expression must be definitely assigned before it is evaluated.
 * @compile/fail/ref=RelationalOperandUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RelationalOperandUnassignedFail.java
 */

class RelationalOperandUnassignedFail {
    void m() {
        int x;
        boolean r = x == 1;   // error: variable x might not have been initialized
    }
}
