/*
 * @test
 * @summary JLS 14.11.1: a case label with a case constant is dominated by a
 *          preceding unguarded pattern that is unconditional for the wrapper
 *          class of the constant's primitive type.
 * @compile/fail/ref=ConstantDominatedByUnconditionalPatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstantDominatedByUnconditionalPatternFail.java
 */

class ConstantDominatedByUnconditionalPatternFail {
    void m(Integer j) {
        switch (j) {
            case Integer i -> { }
            case 42 -> { }
        }
    }
}
