/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the function type of XYZ throws nothing
 *          because no exception type is covered by every throws clause; a
 *          lambda body throwing a checked exception is a compile-time error.
 * @compile/fail/ref=FunctionTypeThrowsNotCovered.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeThrowsNotCovered.java
 */

import java.io.EOFException;
import java.io.IOException;

interface FX2 { void m() throws IOException; }
interface FY2 { void m() throws EOFException; }
interface FZ2 { void m() throws ClassNotFoundException; }
interface FXYZ extends FX2, FY2, FZ2 {}

class FunctionTypeThrowsNotCovered {
    FXYZ a = () -> { throw new IOException(); };   // error: unreported IOException
}
