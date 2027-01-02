/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): "If the form is TypeName . Identifier,
 *          then the compile-time declaration must be static, or a
 *          compile-time error occurs."  Here m() is an instance method.
 * @compile/fail/ref=TypeNameInvocationOfInstanceMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameInvocationOfInstanceMethod.java
 */

class TypeNameInvocationOfInstanceMethod {
    void m() { }

    static void f() {
        TypeNameInvocationOfInstanceMethod.m();   // error: non-static method m() cannot be referenced from a static context
    }
}
