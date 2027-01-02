/*
 * @test
 * @summary JLS 4.12.6 (Java SE 8): there are no instances of interfaces, so
 *          directly instantiating an interface type with new is a
 *          compile-time error.
 * @compile/fail/ref=InterfaceInstantiation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInstantiation.java
 */

interface Colorable {
    void setColor(byte r, byte g, byte b);
}

public class InterfaceInstantiation {
    void m() {
        Colorable c = new Colorable();
    }
}
