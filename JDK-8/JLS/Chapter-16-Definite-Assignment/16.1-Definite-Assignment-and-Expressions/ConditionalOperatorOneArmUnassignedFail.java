/*
 * @test
 * @summary JLS 16.1.6 (Java SE 8): for a non-boolean conditional expression
 *          a ? b : c, V is definitely assigned after the expression iff V is
 *          definitely assigned after b and after c; assigning x only in the
 *          then-arm leaves x not definitely assigned.
 * @compile/fail/ref=ConditionalOperatorOneArmUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOperatorOneArmUnassignedFail.java
 */

class ConditionalOperatorOneArmUnassignedFail {
    void m(boolean flag) {
        int x;
        int y = flag ? (x = 1) : 0;
        int z = x;   // error: variable x might not have been initialized
    }
}
