/*
 * @test
 * @summary JLS 8.4.3.2: unqualified references to instance methods from a
 *          static context are disallowed.
 * @compile/fail/ref=StaticMethodCannotInvokeInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotInvokeInstanceMethod.java
 */

class StaticMethodCannotInvokeInstanceMethod {
    void g() {}
    static void f() {
        g();   // error: non-static method g() cannot be referenced from a static context
    }
}
