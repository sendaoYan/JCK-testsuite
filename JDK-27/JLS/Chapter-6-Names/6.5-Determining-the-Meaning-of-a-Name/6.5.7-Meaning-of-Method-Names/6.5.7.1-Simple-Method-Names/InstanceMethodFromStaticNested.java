/*
 * @test
 * @summary JLS 6.5.7.1: a simple method invocation of an instance method of an
 *          enclosing class from a nested class that is not an inner class of
 *          that class is a compile-time error (here a static nested class).
 * @compile/fail/ref=InstanceMethodFromStaticNested.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceMethodFromStaticNested.java
 */

class InstanceMethodFromStaticNested {
    void inst() {}

    static class Nested {
        void m() {
            inst();   // error: non-static method inst() cannot be referenced from a static context
        }
    }
}
