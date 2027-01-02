/*
 * @test
 * @summary JLS 14.11.1: a case label with more than one case pattern is
 *          dominated if any one of its patterns is dominated by a pattern in a
 *          preceding unguarded case label.
 * @compile/fail/ref=MultiPatternLabelDominatedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultiPatternLabelDominatedFail.java
 */

class MultiPatternLabelDominatedFail {
    void m(Object o) {
        switch (o) {
            case Number _ -> { }
            case Integer _, String _ -> { }
            default -> { }
        }
    }
}
