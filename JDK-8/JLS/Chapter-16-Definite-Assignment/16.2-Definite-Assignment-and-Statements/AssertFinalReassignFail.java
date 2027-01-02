/*
 * @test
 * @summary JLS 16.2.8 (Java SE 8): V is definitely unassigned after an assert
 *          statement iff V is definitely unassigned before it AND definitely
 *          unassigned after e1 when true; after "(k = 1) == 1" is true, k is
 *          assigned, so assigning the blank final k again is an error.
 * @compile/fail/ref=AssertFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssertFinalReassignFail.java
 */

class AssertFinalReassignFail {
    void m() {
        final int k;
        assert (k = 1) == 1;
        k = 2;   // error: variable k might already have been assigned
    }
}
