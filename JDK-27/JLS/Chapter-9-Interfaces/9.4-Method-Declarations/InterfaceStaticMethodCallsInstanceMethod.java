/*
 * @test
 * @summary JLS 9.4: references to an instance method from a static context are
 *          restricted; a static interface method cannot call an unqualified
 *          instance method of the interface.
 * @compile/fail/ref=InterfaceStaticMethodCallsInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodCallsInstanceMethod.java
 */

interface InterfaceStaticMethodCallsInstanceMethod {
    void a();

    static void b() {
        a();   // error: non-static method a() cannot be referenced from static context
    }
}
