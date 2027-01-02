/*
 * @test
 * @summary JLS 8.4.8: a class does not inherit private or static methods from
 *          its superinterface types; invoking them by simple name in the
 *          implementing class is a compile-time error.
 * @compile/fail/ref=InterfaceMethodNotInherited.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodNotInherited.java
 */

interface I {
    private void p() {}
    static void s() {}
}

class InterfaceMethodNotInherited implements I {
    void m() {
        p();   // error: cannot find symbol (private interface method not inherited)
        s();   // error: cannot find symbol (static interface method not inherited)
    }
}
