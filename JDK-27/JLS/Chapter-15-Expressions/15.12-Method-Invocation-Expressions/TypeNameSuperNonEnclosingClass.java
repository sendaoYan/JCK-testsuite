/*
 * @test
 * @summary JLS 15.12.1: for TypeName.super.Identifier where TypeName denotes
 *          a class C, it is a compile-time error if C is not a lexically
 *          enclosing class declaration of the method invocation.
 * @compile/fail/ref=TypeNameSuperNonEnclosingClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperNonEnclosingClass.java
 */

class SuperBase { void foo() { } }
class OtherClass extends SuperBase { }

class TypeNameSuperNonEnclosingClass extends SuperBase {
    void t() {
        OtherClass.super.foo();
    }
}
