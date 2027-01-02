/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "If a method reference expression has the
 *          form ExpressionName :: Identifier or Primary :: Identifier, it is
 *          a compile-time error if the type of the ExpressionName or Primary
 *          is not a reference type."  Here x has primitive type int.
 * @compile/fail/ref=MethodReferenceNonReferencePrimary.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceNonReferencePrimary.java
 */

class MethodReferenceNonReferencePrimary {
    void m() {
        int x = 0;
        Runnable r = x::toString;   // error: invalid method reference: int is not a reference type
    }
}
