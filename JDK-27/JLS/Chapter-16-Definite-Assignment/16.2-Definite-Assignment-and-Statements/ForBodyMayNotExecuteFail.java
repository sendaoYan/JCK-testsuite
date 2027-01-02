/*
 * @test
 * @summary JLS 16.2.12: the body of a for statement may not execute (the
 *          condition may be false initially), so a variable assigned only in
 *          the body is not definitely assigned after the statement.
 * @compile/fail/ref=ForBodyMayNotExecuteFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForBodyMayNotExecuteFail.java
 */

class ForBodyMayNotExecuteFail {
    int m() {
        int x;
        for (int i = 0; i < 3; i++) {
            x = i;
        }
        return x;   // error: variable x might not have been initialized
    }
}
