/*
 * @test
 * @summary JLS 16.2.15: a variable is definitely assigned before a catch block
 *          iff it is definitely assigned before the try block; assigning it in
 *          the try block does not make it definitely assigned in the catch
 *          block, so reading it there is a compile-time error.
 * @compile/fail/ref=TryCatchDAFromBeforeTryFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryCatchDAFromBeforeTryFail.java
 */

class TryCatchDAFromBeforeTryFail {
    void m() {
        int x;
        try {
            x = 1;
        } catch (RuntimeException e) {
            int y = x;   // error: variable x might not have been initialized
        }
    }
}
