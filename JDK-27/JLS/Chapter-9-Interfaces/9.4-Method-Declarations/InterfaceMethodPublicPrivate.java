/*
 * @test
 * @summary JLS 9.4: it is a compile-time error if an interface method
 *          declaration has more than one of the access modifiers public and
 *          private.
 * @compile/fail/ref=InterfaceMethodPublicPrivate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodPublicPrivate.java
 */

interface InterfaceMethodPublicPrivate {
    public private void m();
}
