/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "If a method reference expression has the
 *          form super :: Identifier, let T be the type declaration
 *          immediately enclosing the method reference expression. It is a
 *          compile-time error if T is the class Object or T is an
 *          interface."
 * @compile/fail/ref=MethodReferenceSuperInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceSuperInInterface.java
 */

interface MethodReferenceSuperInInterface {
    default void m() {
        Runnable r = super::toString;   // error: super cannot be referenced in an interface
    }
}
