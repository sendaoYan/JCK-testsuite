/*
 * @test
 * @summary JLS 14.16 (Java SE 8): a continue statement with a label must refer
 *          to a label within the immediately enclosing method, constructor,
 *          initializer, or lambda body; an undefined label is a compile-time
 *          error.
 * @compile/fail/ref=ContinueUndefinedLabelFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ContinueUndefinedLabelFail.java
 */

class ContinueUndefinedLabelFail {
    void m() {
        for (;;) {
            continue nope;   // error: undefined label nope
        }
    }
}
