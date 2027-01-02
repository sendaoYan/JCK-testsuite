/*
 * @test
 * @summary JLS 14.3 (Example 14.3-1): the scope of a local class declaration
 *          encompasses its whole declaration, so a local class named Cyclic
 *          extending Cyclic is cyclic rather than extending an enclosing member
 *          class of the same name.
 * @compile/fail/ref=Example1431CyclicFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example1431CyclicFail.java
 */

class Example1431CyclicFail {
    class Cyclic { }

    void foo() {
        new Cyclic();
        class Cyclic extends Cyclic { }
    }
}
