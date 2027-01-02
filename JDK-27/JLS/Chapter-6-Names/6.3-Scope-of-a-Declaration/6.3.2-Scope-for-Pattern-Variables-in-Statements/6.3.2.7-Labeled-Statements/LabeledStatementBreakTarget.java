/*
 * @test
 * @summary JLS 6.3.2.7: a labeled statement does not introduce a pattern
 *          variable if the contained statement contains a reachable break
 *          statement for which the labeled statement is the break target.
 * @compile/fail/ref=LabeledStatementBreakTarget.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabeledStatementBreakTarget.java
 */

class LabeledStatementBreakTarget {
    static int m(Object o) {
        L: if (!(o instanceof String s)) {
            break L;
        }
        return s.length();   // error: s is not in scope after the labeled statement
    }
}
