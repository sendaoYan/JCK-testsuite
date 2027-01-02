/*
 * @test
 * @summary JLS 9.4.1.2 (Java SE 8): the return type of an overriding interface
 *          method must be return-type-substitutable for the return type of the
 *          overridden interface method (8.4.8.3).
 * @compile/fail/ref=InterfaceMethodIncompatibleReturnType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodIncompatibleReturnType.java
 */

interface A {
    Object m();
}
interface B extends A {
    int m();   // error: int is not return-type-substitutable for Object
}
