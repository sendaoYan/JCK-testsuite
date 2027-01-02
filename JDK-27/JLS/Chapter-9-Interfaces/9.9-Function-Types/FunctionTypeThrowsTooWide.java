/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the function type of XY has throws clause
 *          EOFException, not IOException; a lambda whose body throws
 *          IOException does not conform.
 * @compile/fail/ref=FunctionTypeThrowsTooWide.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeThrowsTooWide.java
 */

import java.io.EOFException;
import java.io.IOException;

interface X {
    void m() throws IOException;
}

interface Y {
    void m() throws EOFException;
}

interface XY extends X, Y {}

class FunctionTypeThrowsTooWide {
    XY a = () -> { throw new IOException(); };   // error: unreported IOException
}
