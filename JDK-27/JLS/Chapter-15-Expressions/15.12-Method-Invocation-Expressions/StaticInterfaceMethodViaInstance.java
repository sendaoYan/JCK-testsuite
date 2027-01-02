/*
 * @test
 * @summary JLS 15.12.3: for a method invocation of the form
 *          ExpressionName.Identifier or Primary.Identifier, the compile-time
 *          declaration must not be a static method declared in an interface.
 * @compile/fail/ref=StaticInterfaceMethodViaInstance.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInterfaceMethodViaInstance.java
 */

interface StaticIface {
    static void staticInterfaceMethod() {}
}

class StaticInterfaceMethodViaInstance {
    void test(StaticIface i) {
        i.staticInterfaceMethod();   // error: static interface method cannot be invoked via an instance
    }
}
