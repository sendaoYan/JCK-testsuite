/*
 * @test
 * @summary JLS 9.4: it is a compile-time error if an interface method
 *          declaration that contains the keyword private also contains the
 *          keyword default.
 * @compile/fail/ref=InterfaceMethodPrivateDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodPrivateDefault.java
 */

interface InterfaceMethodPrivateDefault {
    private default void m() {}
}
