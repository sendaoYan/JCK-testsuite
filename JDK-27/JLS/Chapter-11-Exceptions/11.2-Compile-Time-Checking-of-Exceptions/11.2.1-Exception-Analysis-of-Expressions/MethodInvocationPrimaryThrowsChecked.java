/*
 * @test
 * @summary JLS 11.2.1: a method invocation expression of the form Primary.[TypeArguments]
 *          Identifier can throw an exception class E that the Primary expression
 *          can throw.
 * @compile/fail/ref=MethodInvocationPrimaryThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodInvocationPrimaryThrowsChecked.java
 */

import java.io.IOException;

class MethodInvocationPrimaryThrowsChecked {
    void m() {
        f().g();   // error: unreported IOException thrown by the Primary expression f()
    }

    Helper f() throws IOException { return new Helper(); }

    static class Helper {
        void g() {}
    }
}
