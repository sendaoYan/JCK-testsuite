/*
 * @test
 * @summary JLS 11.2.1: for every kind of expression other than those with
 *          dedicated rules, the expression can throw an exception class E if
 *          and only if one of its immediate subexpressions can throw E.
 * @compile/fail/ref=OtherExpressionSubexpressionThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OtherExpressionSubexpressionThrowsChecked.java
 */

import java.io.IOException;

class OtherExpressionSubexpressionThrowsChecked {
    void m() {
        int x = f() + 1;   // error: unreported IOException thrown by subexpression f()
    }

    int f() throws IOException { return 1; }
}
