/*
 * @test
 * @summary JLS 16.2.11: a variable is [un]assigned before the condition of a
 *          do statement iff it is [un]assigned after the body; an empty body
 *          does not assign it, so reading it in the condition is an error.
 * @compile/fail/ref=DoConditionUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DoConditionUnassignedFail.java
 */

class DoConditionUnassignedFail {
    void m() {
        int x;
        do { } while (x == 1);   // error: variable x might not have been initialized
    }
}
