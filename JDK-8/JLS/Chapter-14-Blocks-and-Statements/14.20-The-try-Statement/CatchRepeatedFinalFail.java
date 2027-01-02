/*
 * @test
 * @summary JLS 14.20 (Java SE 8): it is a compile-time error if final appears
 *          more than once as a modifier for an exception parameter declaration.
 * @compile/fail/ref=CatchRepeatedFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchRepeatedFinalFail.java
 */

class CatchRepeatedFinalFail {
    void m() {
        try {
        } catch (final final Exception e) {   // error: repeated modifier
        }
    }
}
