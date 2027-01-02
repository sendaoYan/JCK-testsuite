/*
 * @test
 * @summary JLS 16.2.15 (Java SE 8): V is definitely unassigned before a
 *          finally block only if V is definitely unassigned after the try
 *          block (and after every catch block); the try block assigns the
 *          blank final k, so assigning k again in finally is an error.
 * @compile/fail/ref=TryFinallyFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryFinallyFinalReassignFail.java
 */

class TryFinallyFinalReassignFail {
    void m() {
        final int k;
        try {
            k = 1;
        } finally {
            k = 2;   // error: variable k might already have been assigned
        }
    }
}
