/*
 * @test
 * @summary JLS 11.2.1: a switch expression can throw an exception class E that
 *          its selector expression can throw.
 * @compile/fail/ref=SwitchExpressionSelectorThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionSelectorThrowsChecked.java
 */

import java.io.IOException;

class SwitchExpressionSelectorThrowsChecked {
    int m() {
        return switch (f()) {   // error: unreported IOException thrown by selector expression
            case 0 -> 1;
            default -> 2;
        };
    }

    int f() throws IOException { return 1; }
}
