/*
 * @test
 * @summary JLS 6.3.1.1: a && b has no rule for introducing a pattern variable
 *          when false, so a pattern variable introduced by the left operand
 *          when true is not in scope after the && expression.
 * @compile/fail/ref=ConditionalAndNotIntroducedWhenFalse.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndNotIntroducedWhenFalse.java
 */

class ConditionalAndNotIntroducedWhenFalse {
    void m(Object a, boolean c) {
        boolean r = (a instanceof String s) && c;
        s.length();   // error: s is not in scope after &&
    }
}
