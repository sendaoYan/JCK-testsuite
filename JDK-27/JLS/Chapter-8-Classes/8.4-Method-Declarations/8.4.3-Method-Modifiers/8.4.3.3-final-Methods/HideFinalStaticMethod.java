/*
 * @test
 * @summary JLS 8.4.3.3: it is a compile-time error for a subclass to hide a
 *          static method that is declared final.
 * @compile/fail/ref=HideFinalStaticMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US HideFinalStaticMethod.java
 */
class HideFinalBase {
    static final void m() {}
}

class HideFinalStaticMethod extends HideFinalBase {
    static void m() {}   // error: cannot hide final static method
}
