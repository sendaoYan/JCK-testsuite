/*
 * @test
 * @summary JLS 11.2.2 (Java SE 8): an explicit constructor invocation statement
 *          can throw the exception classes of the throws clause of the
 *          constructor that is invoked.
 * @compile/fail/ref=ExplicitConstructorInvocationThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExplicitConstructorInvocationThrowsChecked.java
 */

import java.io.IOException;

class ExplicitConstructorInvocationThrowsChecked {
    ExplicitConstructorInvocationThrowsChecked() throws IOException {}

    ExplicitConstructorInvocationThrowsChecked(int x) {
        this();   // error: unreported IOException from invoked constructor
    }
}
