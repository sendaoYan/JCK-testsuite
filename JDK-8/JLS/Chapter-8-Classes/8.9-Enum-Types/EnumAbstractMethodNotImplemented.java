/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): it is a compile-time error if an enum
 *          declaration has an abstract method unless all enum constants provide
 *          concrete implementations.
 * @compile/fail/ref=EnumAbstractMethodNotImplemented.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumAbstractMethodNotImplemented.java
 */

enum EnumAbstractMethodNotImplemented {
    A;                    // no class body, does not implement m()
    abstract void m();
}
