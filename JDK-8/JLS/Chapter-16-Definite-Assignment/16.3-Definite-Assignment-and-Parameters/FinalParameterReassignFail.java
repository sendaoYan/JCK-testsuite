/*
 * @test
 * @summary JLS 16.3 / 8.4.1 (Java SE 8): a formal parameter is definitely assigned
 *          before the method body; a final parameter may not be assigned again.
 * @compile/fail/ref=FinalParameterReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FinalParameterReassignFail.java
 */

class FinalParameterReassignFail {
    void m(final int p) {
        p = 2;   // error: final parameter p may not be assigned
    }
}
