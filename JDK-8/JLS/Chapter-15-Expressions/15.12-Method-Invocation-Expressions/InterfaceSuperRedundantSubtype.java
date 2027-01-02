/*
 * @test
 * @summary JLS 15.12.1 (Java SE 8): for I.super.m(), where I is an interface
 *          and T is the enclosing type, "It is a compile-time error if I is
 *          not a direct superinterface of T, or if there exists some other
 *          direct superclass or direct superinterface of T, J, such that J is
 *          a subtype of I."  Here J extends I and both are direct
 *          superinterfaces of the class.
 * @compile/fail/ref=InterfaceSuperRedundantSubtype.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceSuperRedundantSubtype.java
 */

interface I3 {
    default String m() { return "I"; }
}

interface J3 extends I3 { }

class InterfaceSuperRedundantSubtype implements I3, J3 {
    public String m() {
        return I3.super.m();   // error: redundant supertype J3 is a subtype of I3
    }
}
