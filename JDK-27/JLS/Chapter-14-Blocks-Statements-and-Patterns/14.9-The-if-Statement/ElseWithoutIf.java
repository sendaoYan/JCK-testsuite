/*
 * @test
 * @summary JLS 14.9.1: an else clause may appear only as part of an if
 *          statement; an orphaned else is a compile-time error.
 * @compile/fail/ref=ElseWithoutIf.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ElseWithoutIf.java
 */

class ElseWithoutIf {
    void m() {
        else { }   // error: 'else' without 'if'
    }
}
