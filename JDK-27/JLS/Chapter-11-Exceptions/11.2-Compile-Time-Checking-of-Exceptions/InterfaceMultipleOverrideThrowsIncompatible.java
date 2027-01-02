/*
 * @test
 * @summary JLS 11.2: when interfaces are involved, more than one method
 *          declaration may be overridden by a single overriding declaration; in
 *          this case the overriding declaration must have a throws clause that
 *          is compatible with all the overridden declarations (JLS 9.4.1).
 * @compile/fail/ref=InterfaceMultipleOverrideThrowsIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMultipleOverrideThrowsIncompatible.java
 */

import java.io.IOException;

interface I1 {
    void m() throws IOException;
}

interface I2 {
    void m() throws ClassNotFoundException;
}

class InterfaceMultipleOverrideThrowsIncompatible implements I1, I2 {
    public void m() throws IOException {}   // error: incompatible with I2.m()
}
