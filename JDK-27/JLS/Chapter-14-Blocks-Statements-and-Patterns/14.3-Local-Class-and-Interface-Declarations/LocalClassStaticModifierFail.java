/*
 * @test
 * @summary JLS 14.3: a local class or interface declaration may not have the
 *          modifier static.
 * @compile/fail/ref=LocalClassStaticModifierFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassStaticModifierFail.java
 */

class LocalClassStaticModifierFail {
    void m() {
        static class L {}   // error: modifier static not allowed here
    }
}
