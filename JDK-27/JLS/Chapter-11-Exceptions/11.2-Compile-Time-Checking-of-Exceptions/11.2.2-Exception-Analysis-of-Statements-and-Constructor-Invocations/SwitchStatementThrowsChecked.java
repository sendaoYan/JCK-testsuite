/*
 * @test
 * @summary JLS 11.2.2: a switch statement can throw an exception class E when
 *          its selector expression can throw E or when some switch rule body or
 *          switch labeled statement group can throw E.
 * @compile/fail/ref=SwitchStatementThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchStatementThrowsChecked.java
 */

import java.io.IOException;

class SwitchStatementThrowsChecked {
    void selector() {
        switch (f()) {   // error: unreported IOException thrown by selector expression
            case 0:
                break;
            default:
                break;
        }
    }

    void ruleBody(int x) {
        switch (x) {
            case 0 -> throw new IOException();   // error: unreported IOException thrown by rule body
            default -> { }
        }
    }

    int f() throws IOException { return 1; }
}
