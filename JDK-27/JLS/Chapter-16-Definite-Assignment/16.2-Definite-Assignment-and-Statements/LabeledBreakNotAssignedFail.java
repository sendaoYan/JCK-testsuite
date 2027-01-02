/*
 * @test
 * @summary JLS 16.2.5: V is [un]assigned after a labeled statement L: S iff V
 *          is [un]assigned after S and before every break that may exit L: S;
 *          a variable assigned only after the break is not definitely assigned
 *          before the break, so it is not definitely assigned after L: S.
 * @compile/fail/ref=LabeledBreakNotAssignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabeledBreakNotAssignedFail.java
 */

class LabeledBreakNotAssignedFail {
    int m(boolean b) {
        int x;
        L: {
            if (b) break L;
            x = 1;
        }
        return x;   // error: variable x might not have been initialized
    }
}
