/*
 * @test
 * @summary JLS 14.3 Example 14.3-1 (Java SE 8): the scope of a local class
 *          declaration includes its own declaration (so class Cyclic extends
 *          Cyclic is a cyclic definition), and a local class name cannot be
 *          redeclared within the same method or an enclosing block.
 * @compile/fail/ref=Example143Fail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example143Fail.java
 */

class Global {
    class Cyclic {}

    void foo() {
        new Cyclic(); // create a Global.Cyclic
        class Cyclic extends Cyclic {} // circular definition

        {
            class Local {}
            {
                class Local {} // compile-time error
            }
            class Local {} // compile-time error
            class AnotherLocal {
                void bar() {
                    class Local {} // ok
                }
            }
        }
        class Local {} // ok, not in scope of prior Local
    }
}
