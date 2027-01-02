/*
 * @test
 * @summary JLS 6.4: it is a compile-time error if the name of a local class C
 *          is used to declare a new local class within the scope of C.
 * @compile/fail/ref=LocalClassRedeclareInScope.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassRedeclareInScope.java
 */

class LocalClassRedeclareInScope {
    void m() {
        {
            class L {}
            class L {}   // error: class L is already defined
        }
    }
}
