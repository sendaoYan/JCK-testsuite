/*
 * @test
 * @summary JLS 4.2.5 (Java SE 8): only boolean or Boolean expressions may be
 *          the first operand of the conditional operator ?:; an int condition
 *          is a compile-time error.
 * @compile/fail/ref=ConditionalIntCondition.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalIntCondition.java
 */

class ConditionalIntCondition {
    int m() {
        return 1 ? 2 : 3;
    }
}
