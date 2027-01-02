/*
 * @test
 * @summary JLS 15.12.1: for a method invocation of the form
 *          Primary.Identifier, the type T of the Primary must be a reference
 *          type; calling a method on an int is a compile-time error.
 * @compile/fail/ref=MethodInvocationOnPrimitive.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodInvocationOnPrimitive.java
 */

class MethodInvocationOnPrimitive {
    void t() {
        int x = 1;
        x.foo();
    }
}
