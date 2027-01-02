/*
 * @test
 * @summary JLS 6.3.2.3: a while statement introduces a pattern variable only if
 *          the condition introduces it when false and the body does not contain
 *          a reachable break for which the while statement is the break target.
 *          With a reachable break, s is not in scope after the loop.
 * @compile/fail/ref=WhileBreakNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhileBreakNegative.java
 */

class WhileBreakNegative {
    void m(Object o) {
        while (!(o instanceof String s)) {
            break;   // reachable break targeting the while statement
        }
        s.length();  // error: s is not in scope
    }
}
