/*
 * @test
 * @summary JLS 14.30.3 / 14.11.1: a record pattern dominates another record
 *          pattern when they name the same record class and each component
 *          pattern dominates the corresponding component pattern; the later
 *          case label is therefore dominated.
 * @compile/fail/ref=RecordPatternComponentDominatedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternComponentDominatedFail.java
 */

class RecordPatternComponentDominatedFail {
    record R(Number n) { }

    void m(R r) {
        switch (r) {
            case R(Number x) -> { }
            case R(Integer i) -> { }
        }
    }
}
