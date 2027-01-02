/*
 * @test
 * @summary JLS 8.4.1 / 4.12.4: a final formal parameter may not be assigned a
 *          second time (definite unassignment of a final variable).
 * @compile/fail/ref=FinalParameterReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FinalParameterReassignFail.java
 */

class FinalParameterReassignFail {
    void m(final int p) {
        p = 2;   // error: final parameter p may not be assigned
    }
}
