/*
 * @test
 * @summary JLS 8.4.8.3 (Java SE 8): if the overridden method is protected, then
 *          the overriding method must be protected or public; package access is
 *          a compile-time error.
 * @compile/fail/ref=OverrideProtectedWithPackageAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideProtectedWithPackageAccess.java
 */
class A {
    protected void m() { }
}
class B extends A {
    void m() { }   // error: weaker access privileges
}
