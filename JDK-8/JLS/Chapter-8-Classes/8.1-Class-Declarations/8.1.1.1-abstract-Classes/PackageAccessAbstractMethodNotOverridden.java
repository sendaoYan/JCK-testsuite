/*
 * @test
 * @summary JLS 8.1.1.1 (Java SE 8): a class C has abstract methods if any of its
 *          superclasses has an abstract method declared with package access and
 *          no method overrides it from C or from a superclass of C. A
 *          non-abstract subclass in another package is therefore a compile-time
 *          error, even if it declares a method with the same signature (a
 *          package-access method is not inherited across packages).
 * @compile/fail/ref=PackageAccessAbstractMethodNotOverridden.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbsP.java PackageAccessAbstractMethodNotOverridden.java
 */
package b;

class PackageAccessAbstractMethodNotOverridden extends a.AbsP { }

class AlsoDeclaresM extends a.AbsP {
    void m() { }   // still does not override a.AbsP.m: not inherited across packages
}
