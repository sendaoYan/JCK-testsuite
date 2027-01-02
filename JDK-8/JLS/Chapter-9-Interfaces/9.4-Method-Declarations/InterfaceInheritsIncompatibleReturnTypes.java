/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): when an interface inherits several abstract
 *          methods with override-equivalent signatures, one inherited method
 *          must be return-type-substitutable for every other inherited method,
 *          or else a compile-time error occurs.
 * @compile/fail/ref=InterfaceInheritsIncompatibleReturnTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInheritsIncompatibleReturnTypes.java
 */

interface X {
    long m();
}
interface Y {
    int m();
}
interface Z extends X, Y {}   // error: types X and Y are incompatible
