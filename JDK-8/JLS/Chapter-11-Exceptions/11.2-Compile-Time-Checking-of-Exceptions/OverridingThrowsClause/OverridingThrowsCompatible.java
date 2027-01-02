/*
 * @test
 * @summary JLS 11.2 / 9.4.1 (Java SE 8): when interfaces are involved, more
 *          than one method declaration may be overridden by a single overriding
 *          declaration; the overriding declaration must have a throws clause
 *          compatible with all overridden declarations. When no common checked
 *          subtype exists the method omits throws; when one declaration throws
 *          Exception and another IOException, declaring IOException is
 *          compatible with both.
 * @compile OverridingThrowsCompatible.java
 */

import java.io.IOException;

interface I1 { void m() throws IOException; }
interface I2 { void m() throws ClassNotFoundException; }
interface I3 { void n() throws IOException; }
interface I4 { void n() throws Exception; }

class OverridingThrowsCompatible implements I1, I2, I3, I4 {
    public void m() {}                       // compatible with I1 and I2
    public void n() throws IOException {}    // compatible with I3 and I4
}
