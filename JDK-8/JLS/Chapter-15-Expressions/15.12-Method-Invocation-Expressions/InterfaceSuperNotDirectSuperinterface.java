/*
 * @test
 * @summary JLS 15.12.1 (Java SE 8): for I.super.m(), I must be a direct
 *          superinterface of the enclosing type T; otherwise a compile-time
 *          error occurs.  Here I4 is only an indirect superinterface of the
 *          class (through J4).
 * @compile/fail/ref=InterfaceSuperNotDirectSuperinterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceSuperNotDirectSuperinterface.java
 */

interface I4 {
    default String m() { return "I"; }
}

interface J4 extends I4 { }

class InterfaceSuperNotDirectSuperinterface implements J4 {
    public String m() {
        return I4.super.m();   // error: I4 is not a direct superinterface
    }
}
