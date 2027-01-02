/*
 * @test
 * @summary JLS 16.2.12 (Java SE 8): when a for statement has a condition
 *          expression, V is definitely assigned after the for only if it is
 *          definitely assigned after the condition when false; an assignment
 *          only in the body does not make x assigned when the loop executes
 *          zero times.
 * @compile/fail/ref=ForConditionUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForConditionUnassignedFail.java
 */

class ForConditionUnassignedFail {
    void m(boolean c) {
        int x;
        for (; c; ) { x = 1; }
        int y = x;   // error: variable x might not have been initialized
    }
}
