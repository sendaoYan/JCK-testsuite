/*
 * @test
 * @summary JLS 15.25 (Java SE 8): the first expression of the conditional
 *          operator must be of type boolean or Boolean; an int condition is a
 *          compile-time error.
 * @compile/fail/ref=ConditionalNonBooleanCondition.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalNonBooleanCondition.java
 */

class ConditionalNonBooleanCondition {
    int m() { return 1 ? 1 : 2; }
}
