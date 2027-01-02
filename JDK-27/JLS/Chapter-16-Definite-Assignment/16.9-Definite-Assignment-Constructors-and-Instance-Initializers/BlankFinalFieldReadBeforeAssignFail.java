/*
 * @test
 * @summary JLS 16.9: a blank final non-static field is definitely unassigned
 *          before the declaration of any constructor, so reading it in a
 *          constructor body before it is assigned is a compile-time error.
 * @compile/fail/ref=BlankFinalFieldReadBeforeAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldReadBeforeAssignFail.java
 */

class BlankFinalFieldReadBeforeAssignFail {
    final int f;
    BlankFinalFieldReadBeforeAssignFail() {
        int y = f;   // error: variable f might not have been initialized
        f = 1;
    }
}
