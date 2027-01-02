/*
 * @test
 * @summary JLS 14.30.1: it is a compile-time error if a record pattern
 *          contains more than one declaration of a pattern variable with the
 *          same name.
 * @compile/fail/ref=RecordPatternDuplicateVarFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternDuplicateVarFail.java
 */

class RecordPatternDuplicateVarFail {
    record R(int a, int b) { }

    void m(Object o) {
        if (o instanceof R(int x, int x)) { }
    }
}
