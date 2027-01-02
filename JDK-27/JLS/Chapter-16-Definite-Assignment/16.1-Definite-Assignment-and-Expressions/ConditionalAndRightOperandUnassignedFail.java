/*
 * @test
 * @summary JLS 16.1.2: V is [un]assigned before the right operand b of a && b
 *          iff V is [un]assigned after a when true; reading an unassigned local
 *          in the right operand is a compile-time error.
 * @compile/fail/ref=ConditionalAndRightOperandUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndRightOperandUnassignedFail.java
 */

class ConditionalAndRightOperandUnassignedFail {
    boolean m(boolean b) {
        int x;
        boolean r = b && (x == 1);   // error: variable x might not have been initialized
        return r;
    }
}
