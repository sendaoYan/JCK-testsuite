/*
 * @test
 * @summary JLS 16.1.8 (Java SE 8): the left-hand variable of a compound assignment
 *          must be definitely assigned before the expression, because its old
 *          value is read.
 * @compile/fail/ref=CompoundAssignmentUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CompoundAssignmentUnassignedFail.java
 */

class CompoundAssignmentUnassignedFail {
    void m() {
        int x;
        x += 1;   // error: variable x might not have been initialized
    }
}
