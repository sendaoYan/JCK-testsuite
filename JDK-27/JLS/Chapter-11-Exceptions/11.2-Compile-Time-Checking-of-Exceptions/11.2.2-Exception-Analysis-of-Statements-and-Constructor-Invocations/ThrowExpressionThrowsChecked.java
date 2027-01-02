/*
 * @test
 * @summary JLS 11.2.2: a throw statement whose thrown expression has static
 *          type E can throw E and any exception class that the thrown
 *          expression can throw; every such checked exception class must be
 *          caught or declared.
 * @compile/fail/ref=ThrowExpressionThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowExpressionThrowsChecked.java
 */

import java.io.IOException;

class ThrowExpressionThrowsChecked {
    void m() throws Exception {
        throw g2();   // error: Throwable thrown by g2() is not declared
    }

    void n() throws IOException {
        throw g1();   // error: Exception (static type of thrown expression) is not declared
    }

    Exception g1() throws IOException { return null; }

    Exception g2() throws Throwable { return null; }
}
