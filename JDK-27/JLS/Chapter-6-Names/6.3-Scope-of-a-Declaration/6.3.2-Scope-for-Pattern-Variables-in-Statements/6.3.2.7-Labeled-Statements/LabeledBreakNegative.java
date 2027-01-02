/*
 * @test
 * @summary JLS 6.3.2.7: a labeled statement L: S introduces a pattern variable
 *          only if S introduces it and S does not contain a reachable break
 *          for which the labeled statement is the break target. Here the break
 *          L in the labeled block prevents s from being in scope afterwards.
 * @compile/fail/ref=LabeledBreakNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabeledBreakNegative.java
 */

class LabeledBreakNegative {
    void m(Object o) {
        L: {
            if (!(o instanceof String s)) {
                break L;   // reachable break targeting label L
            }
        }
        s.length();  // error: s is not in scope
    }
}
