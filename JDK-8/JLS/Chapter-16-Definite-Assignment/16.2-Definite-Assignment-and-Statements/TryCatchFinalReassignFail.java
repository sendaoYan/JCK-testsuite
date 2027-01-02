/*
 * @test
 * @summary JLS 16.2.15 (Java SE 8): V is definitely unassigned before a catch
 *          block only if V is definitely unassigned after the try block; the
 *          try block assigns the blank final k, so assigning k again in the
 *          catch block is an error.
 * @compile/fail/ref=TryCatchFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryCatchFinalReassignFail.java
 */

class TryCatchFinalReassignFail {
    void m() {
        final int k;
        try {
            k = 1;
        } catch (RuntimeException e) {
            k = 2;   // error: variable k might already have been assigned
        }
    }
}
