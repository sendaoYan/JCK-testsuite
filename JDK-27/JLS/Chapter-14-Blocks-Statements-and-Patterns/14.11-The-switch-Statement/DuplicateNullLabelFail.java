/*
 * @test
 * @summary JLS 14.11.1: no more than one null literal may be associated with a
 *          switch block.
 * @compile/fail/ref=DuplicateNullLabelFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateNullLabelFail.java
 */

class DuplicateNullLabelFail {
    void m(String s) {
        switch (s) {
            case null -> { }
            case null -> { }
        }
    }
}
