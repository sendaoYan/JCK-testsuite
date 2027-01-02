/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the function type of XYZ throws nothing, so
 *          any checked exception thrown by a lambda body is unreported.
 * @compile/fail/ref=FunctionTypeThrowsNotCovered.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeThrowsNotCovered.java
 */

import java.io.EOFException;
import java.io.IOException;

interface X {
    void m() throws IOException;
}

interface Y {
    void m() throws EOFException;
}

interface Z {
    void m() throws ClassNotFoundException;
}

interface XYZ extends X, Y, Z {}

class FunctionTypeThrowsNotCovered {
    XYZ a = () -> { throw new IOException(); };   // error: unreported IOException
}
