/*
 * @test
 * @summary JLS 9.1.1.3: because a nested interface is static, it cannot refer to
 *          an instance variable of its lexically enclosing class.
 * @compile/fail/ref=NestedInterfaceStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NestedInterfaceStaticContext.java
 */

class NestedInterfaceStaticContext {
    int x;

    interface N {
        int v = x;   // error: non-static variable x cannot be referenced from a static context
    }
}
