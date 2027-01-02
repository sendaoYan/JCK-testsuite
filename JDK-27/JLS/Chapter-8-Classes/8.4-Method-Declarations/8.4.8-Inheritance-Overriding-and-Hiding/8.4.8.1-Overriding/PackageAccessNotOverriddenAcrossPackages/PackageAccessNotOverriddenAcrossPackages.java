/*
 * @test
 * @summary JLS 8.4.8.1: a package-access method declared in a class in package a
 *          is not inherited by a subclass in package b; a same-signature
 *          package-access method declared in the subclass is not an override
 *          (so it is legal and does not cause a compile-time error), and
 *          dispatch through the package-a superclass type still invokes the
 *          superclass method. Note: javac accepts "class B extends A { void m() {} }"
 *          across packages because B.m does not override A.m (8.4.8.1 requires
 *          mA to be public, protected, or package access in the same package).
 * @compile a/A.java B.java PackageAccessNotOverriddenAcrossPackages.java
 * @run main a.PackageAccessNotOverriddenAcrossPackages
 */
package a;

import b.B;

public class PackageAccessNotOverriddenAcrossPackages {
    public static void main(String[] args) {
        B b = new B();
        b.callOwn();
        if (b.bCalls != 1 || b.aCalls != 0)
            throw new AssertionError("B.m is a new method, not an override");
        A a = b;
        a.m();   // invokes A.m, because B.m does not override it
        if (a.aCalls != 1 || b.bCalls != 1)
            throw new AssertionError("A.m invoked through A reference");
        System.out.println("PASS");
    }
}
