/*
 * @test
 * @summary JLS 14.16: a continue statement must have an enclosing while, do,
 *          or for statement as its continue target.
 * @compile/fail/ref=ContinueOutsideLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ContinueOutsideLoopFail.java
 */

class ContinueOutsideLoopFail {
    void m() {
        continue;
    }
}
