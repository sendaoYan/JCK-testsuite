/*
 * @test
 * @summary JLS 11.2.3: a class variable initializer of a named class may not throw
 *          a checked exception class.
 * @compile/fail/ref=ClassVariableInitializerThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassVariableInitializerThrowsChecked.java
 */

import java.io.IOException;

class ClassVariableInitializerThrowsChecked {
    static int x = f();   // error: unreported IOException in static field initializer

    static int f() throws IOException { return 1; }
}
