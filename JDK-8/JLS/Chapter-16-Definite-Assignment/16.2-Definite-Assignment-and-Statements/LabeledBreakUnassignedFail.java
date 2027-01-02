/*
 * @test
 * @summary JLS 16.2.5 (Java SE 8): a break statement that may exit the
 *          labeled statement must have the variable definitely assigned
 *          before it; breaking before the assignment leaves x not definitely
 *          assigned after the labeled statement.
 * @compile/fail/ref=LabeledBreakUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabeledBreakUnassignedFail.java
 */

class LabeledBreakUnassignedFail {
    void m(boolean c) {
        int x;
        l: {
            if (c) break l;
            x = 1;
        }
        int y = x;   // error: variable x might not have been initialized
    }
}
