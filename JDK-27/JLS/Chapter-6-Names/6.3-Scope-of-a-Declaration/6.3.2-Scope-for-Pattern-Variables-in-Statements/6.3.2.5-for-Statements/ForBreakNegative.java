/*
 * @test
 * @summary JLS 6.3.2.5: a basic for statement introduces a pattern variable only
 *          if the condition expression introduces it when false and the body
 *          does not contain a reachable break for which the for statement is
 *          the break target. With a reachable break, s is not in scope after
 *          the loop.
 * @compile/fail/ref=ForBreakNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForBreakNegative.java
 */

class ForBreakNegative {
    void m(Object o) {
        for (; !(o instanceof String s); ) {
            break;   // reachable break targeting the for statement
        }
        s.length();  // error: s is not in scope
    }
}
