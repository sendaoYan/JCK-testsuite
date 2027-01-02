/*
 * @test
 * @summary JLS 16.2.15: a variable is definitely unassigned before a catch
 *          block only if it is definitely unassigned after the try block; a
 *          blank final assigned in the try block is therefore already assigned
 *          before the catch block, and assigning it there is an error.
 * @compile/fail/ref=TryCatchBlankFinalDoubleAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryCatchBlankFinalDoubleAssignFail.java
 */

class TryCatchBlankFinalDoubleAssignFail {
    void m() {
        final int k;
        try {
            k = 1;
        } catch (Exception e) {
            k = 2;   // error: variable k might already have been assigned
        }
    }
}
