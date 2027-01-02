/*
 * @test
 * @summary JLS 9.4: the declaration of a static interface method introduces a
 *          static context, in which the keyword this is prohibited.
 * @compile/fail/ref=InterfaceStaticMethodThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodThis.java
 */

interface InterfaceStaticMethodThis {
    static void m() {
        this.hashCode();   // error: this in static context
    }
}
