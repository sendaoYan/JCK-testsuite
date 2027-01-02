/*
 * @test
 * @summary JLS 15.13.1: for a method reference of the form
 *          ExpressionName::Identifier or Primary::Identifier, the single
 *          search must not designate a static method; otherwise there is no
 *          compile-time declaration and a compile-time error occurs.
 * @compile/fail/ref=MethodReferenceBoundStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceBoundStatic.java
 */

import java.util.function.Supplier;

class BoundTarget {
    static String staticMethod() { return "x"; }
}

class MethodReferenceBoundStatic {
    void test(BoundTarget p) {
        Supplier<String> s = p::staticMethod;
    }
}
