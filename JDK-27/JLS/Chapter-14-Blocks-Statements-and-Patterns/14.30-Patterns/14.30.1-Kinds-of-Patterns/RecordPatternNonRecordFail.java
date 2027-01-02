/*
 * @test
 * @summary JLS 14.30.1: if the ReferenceType of a record pattern is not a
 *          record class type, a compile-time error occurs.
 * @compile/fail/ref=RecordPatternNonRecordFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternNonRecordFail.java
 */

class RecordPatternNonRecordFail {
    class C { }

    void m(Object o) {
        if (o instanceof C(int x)) { }
    }
}
