/*
 * @test
 * @summary JLS 14.20 (Java SE 8): an exception parameter of a multi-catch
 *          clause is implicitly declared final; assigning to it is a
 *          compile-time error.
 * @compile/fail/ref=CatchMultiCatchAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchMultiCatchAssignFail.java
 */

class CatchMultiCatchAssignFail {
    void m() {
        try {
            throw new IllegalArgumentException();
        } catch (IllegalArgumentException | IllegalStateException e) {
            e = null;   // error: multi-catch parameter may not be assigned
        }
    }
}
