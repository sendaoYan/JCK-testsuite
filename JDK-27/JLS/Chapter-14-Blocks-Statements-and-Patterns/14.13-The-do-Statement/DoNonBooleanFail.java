/*
 * @test
 * @summary JLS 14.13: the expression of a do statement must have type boolean
 *          or Boolean.
 * @compile/fail/ref=DoNonBooleanFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DoNonBooleanFail.java
 */

class DoNonBooleanFail {
    void m() {
        do { } while (1);
    }
}
