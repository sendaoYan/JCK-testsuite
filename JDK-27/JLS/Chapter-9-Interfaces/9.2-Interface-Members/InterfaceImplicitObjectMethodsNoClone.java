/*
 * @test
 * @summary JLS 9.2: only the public instance methods of Object are implicitly
 *          declared in an interface with no direct superinterfaces; protected
 *          Object methods such as clone and finalize are not members.
 * @compile/fail/ref=InterfaceImplicitObjectMethodsNoClone.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceImplicitObjectMethodsNoClone.java
 */

interface I {}

class InterfaceImplicitObjectMethodsNoClone {
    void m(I i) {
        i.clone();      // error: clone is protected in Object, not implicitly declared
        i.finalize();   // error: finalize is protected in Object, not implicitly declared
    }
}
