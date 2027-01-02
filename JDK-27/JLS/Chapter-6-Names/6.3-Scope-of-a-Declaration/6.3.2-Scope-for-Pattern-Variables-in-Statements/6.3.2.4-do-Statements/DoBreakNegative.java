/*
 * @test
 * @summary JLS 6.3.2.4: a do statement introduces a pattern variable only if the
 *          condition introduces it when false and the body does not contain a
 *          reachable break for which the do statement is the break target.
 *          With a reachable break, s is not in scope after the loop.
 * @compile/fail/ref=DoBreakNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DoBreakNegative.java
 */

class DoBreakNegative {
    void m(Object o) {
        do {
            break;   // reachable break targeting the do statement
        } while (!(o instanceof String s));
        s.length();  // error: s is not in scope
    }
}
