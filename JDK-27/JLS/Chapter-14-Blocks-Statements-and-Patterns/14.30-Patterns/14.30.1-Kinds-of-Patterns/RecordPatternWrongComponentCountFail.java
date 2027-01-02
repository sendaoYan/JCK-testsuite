/*
 * @test
 * @summary JLS 14.30.1: the length of a record pattern's component pattern list
 *          must be the same as the length of the record component list.
 * @compile/fail/ref=RecordPatternWrongComponentCountFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternWrongComponentCountFail.java
 */

class RecordPatternWrongComponentCountFail {
    record R(int a, int b) { }

    void m(Object o) {
        if (o instanceof R(int x)) { }
    }
}
