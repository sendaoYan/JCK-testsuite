/*
 * @test
 * @summary JLS 14.11.1: a default label is dominated by a preceding unguarded
 *          case pattern that is unconditional for the selector type.
 * @compile/fail/ref=DefaultDominatedByUnconditionalPatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultDominatedByUnconditionalPatternFail.java
 */

class DefaultDominatedByUnconditionalPatternFail {
    void m(Object o) {
        switch (o) {
            case Object obj -> { }
            default -> { }
        }
    }
}
