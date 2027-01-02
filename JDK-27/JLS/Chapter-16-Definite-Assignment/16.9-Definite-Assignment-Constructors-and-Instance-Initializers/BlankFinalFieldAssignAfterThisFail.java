/*
 * @test
 * @summary JLS 16.9: a blank final non-static field of C is definitely
 *          assigned after an alternate constructor invocation, so assigning it
 *          again in the constructor body is a compile-time error.
 * @compile/fail/ref=BlankFinalFieldAssignAfterThisFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldAssignAfterThisFail.java
 */

class BlankFinalFieldAssignAfterThisFail {
    final int f;
    BlankFinalFieldAssignAfterThisFail() {
        this(1);
        f = 2;   // error: variable f might already have been assigned
    }
    BlankFinalFieldAssignAfterThisFail(int x) {
        f = x;
    }
}
