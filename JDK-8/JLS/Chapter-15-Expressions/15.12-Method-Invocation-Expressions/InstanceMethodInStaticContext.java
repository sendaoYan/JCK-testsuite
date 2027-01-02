/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): for a method invocation of the form
 *          MethodName where the compile-time declaration is an instance
 *          method, "It is a compile-time error if the method invocation
 *          occurs in a static context."
 * @compile/fail/ref=InstanceMethodInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceMethodInStaticContext.java
 */

class InstanceMethodInStaticContext {
    void m() { }

    static void f() {
        m();   // error: non-static method m() cannot be referenced from a static context
    }
}
