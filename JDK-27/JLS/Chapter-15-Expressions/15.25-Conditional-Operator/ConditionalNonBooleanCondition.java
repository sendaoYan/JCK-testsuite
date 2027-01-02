/*
 * @test
 * @summary JLS 15.25: the first operand of the conditional operator must be
 *          of type boolean or Boolean; an int condition is a compile-time
 *          error.
 * @compile/fail/ref=ConditionalNonBooleanCondition.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalNonBooleanCondition.java
 */

class ConditionalNonBooleanCondition {
    Object m(int c) { return c ? "a" : "b"; }
}
