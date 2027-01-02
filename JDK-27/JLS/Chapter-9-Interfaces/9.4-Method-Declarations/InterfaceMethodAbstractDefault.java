/*
 * @test
 * @summary JLS 9.4: it is a compile-time error if an interface method
 *          declaration has more than one of the keywords abstract, default,
 *          and static.
 * @compile/fail/ref=InterfaceMethodAbstractDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodAbstractDefault.java
 */

interface InterfaceMethodAbstractDefault {
    abstract default void m();
}
