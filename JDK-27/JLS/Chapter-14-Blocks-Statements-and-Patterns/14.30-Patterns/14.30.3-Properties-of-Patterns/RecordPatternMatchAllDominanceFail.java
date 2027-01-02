/*
 * @test
 * @summary JLS 14.30.3: a pattern p dominates a match-all pattern with type T
 *          if p is unconditional for T; Number x dominates the match-all
 *          pattern for the Number component of R.
 * @compile/fail/ref=RecordPatternMatchAllDominanceFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternMatchAllDominanceFail.java
 */

class RecordPatternMatchAllDominanceFail {
    record R(Number n) { }

    void m(R r) {
        switch (r) {
            case R(Number x) -> { }
            case R(_) -> { }
        }
    }
}
