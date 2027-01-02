/*
 * @test
 * @summary JLS 11.2 / 9.4.1 (Java SE 8): an overriding declaration's throws
 *          clause must be compatible with all overridden declarations; declaring
 *          IOException when another overridden interface method declares only
 *          ClassNotFoundException is a compile-time error.
 * @compile/fail/ref=OverridingThrowsIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverridingThrowsIncompatible.java
 */

import java.io.IOException;

interface I1 { void m() throws IOException; }
interface I2 { void m() throws ClassNotFoundException; }

class OverridingThrowsIncompatible implements I1, I2 {
    public void m() throws IOException {}   // error: I2.m does not throw IOException
}
