/*
 * @test
 * @summary JLS 16.1.9: V is definitely assigned after a++ iff a is V or V is
 *          definitely assigned after the operand; thus x is definitely
 *          assigned after "x++" (even though the increment itself reads the
 *          unassigned x, which is the only error), so x is definitely
 *          assigned after an if-else whose arms are "x++" and "x = 1".
 * @compile/fail/ref=IncrementInIfElseUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncrementInIfElseUnassignedFail.java
 */

class IncrementInIfElseUnassignedFail {
    int m(boolean b) {
        int x;
        if (b) {
            x++;   // error: variable x might not have been initialized
        } else {
            x = 1;
        }
        return x;   // no error: x is definitely assigned after both arms
    }
}
