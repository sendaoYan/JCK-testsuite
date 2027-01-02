/*
 * @test
 * @summary JLS 14.30.1: the match-all pattern can only appear directly in the
 *          component pattern list of a record pattern.
 * @compile/fail/ref=MatchAllOutsideRecordPatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MatchAllOutsideRecordPatternFail.java
 */

class MatchAllOutsideRecordPatternFail {
    void m(Object o) {
        if (o instanceof _) { }
    }
}
