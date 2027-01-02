/*
 * @test
 * @summary JLS 15.12.1 with 15.12.3 (Java SE 8): a method invocation of the
 *          form super.m() occurring in a static context is a compile-time error.
 * @compile/fail/ref=SuperInvocationInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperInvocationInStaticContext.java
 */

class SuperBase {
    void m() { }
}

class SuperInvocationInStaticContext extends SuperBase {
    static void f() {
        super.m();   // error: non-static variable super cannot be referenced from a static context
    }
}
