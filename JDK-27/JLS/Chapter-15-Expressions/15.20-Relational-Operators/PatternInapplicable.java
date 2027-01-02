/*
 * @test
 * @summary JLS 15.20.2: when instanceof is the pattern match operator, the
 *          pattern must be applicable at the type of the RelationalExpression;
 *          an Integer pattern is not applicable at type String.
 * @compile/fail/ref=PatternInapplicable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PatternInapplicable.java
 */

class PatternInapplicable {
    void m(String s) { if (s instanceof Integer i) { } }
}
