/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): "If the compile-time declaration is void,
 *          then the method invocation must be a top level expression ... or a
 *          compile-time error occurs."  Using a void invocation as the
 *          initializer of a variable is not a top-level expression.
 * @compile/fail/ref=VoidInvocationNotTopLevel.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VoidInvocationNotTopLevel.java
 */

class VoidInvocationNotTopLevel {
    static void nothing() { }

    Object m() {
        Object o = nothing();   // error: 'void' type not allowed here
        return o;
    }
}
