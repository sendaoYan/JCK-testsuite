/*
 * @test
 * @summary JLS 16.9: V is [un]assigned before a constructor invocation iff V
 *          is [un]assigned after the prologue, and a blank final non-static
 *          field of C is definitely assigned after an alternate constructor
 *          invocation; assigning f in the prologue before this(...) therefore
 *          makes the invocation see f as already assigned (javac reports
 *          var.might.already.be.assigned at the this(...) invocation).
 * @compile/fail/ref=BlankFinalFieldAssignBeforeThisFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldAssignBeforeThisFail.java
 */

class BlankFinalFieldAssignBeforeThisFail {
    final int f;
    BlankFinalFieldAssignBeforeThisFail() {
        f = 1;
        this(1);
    }
    BlankFinalFieldAssignBeforeThisFail(int x) {
        f = x;
    }
}
