/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the function type of XY has throws clause
 *          EOFException, not IOException; a lambda body throwing IOException
 *          does not conform and is a compile-time error.
 * @compile/fail/ref=FunctionTypeThrowsTooWide.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeThrowsTooWide.java
 */

import java.io.EOFException;
import java.io.IOException;

interface FX { void m() throws IOException; }
interface FY { void m() throws EOFException; }
interface FXY extends FX, FY {}

class FunctionTypeThrowsTooWide {
    FXY a = () -> { throw new IOException(); };   // error: unreported IOException
}
