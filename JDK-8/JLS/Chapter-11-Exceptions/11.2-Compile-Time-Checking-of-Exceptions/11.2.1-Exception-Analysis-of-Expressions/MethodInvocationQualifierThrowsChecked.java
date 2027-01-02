/*
 * @test
 * @summary JLS 11.2.1 (Java SE 8): a method invocation expression of the form
 *          Primary . Identifier can throw an exception class if the Primary
 *          expression can throw it.
 * @compile/fail/ref=MethodInvocationQualifierThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodInvocationQualifierThrowsChecked.java
 */

import java.io.IOException;

class MethodInvocationQualifierThrowsChecked {
    void m() {
        f().g();   // error: unreported IOException from qualifying expression f()
    }

    Helper f() throws IOException { return null; }

    static class Helper {
        void g() {}
    }
}
