/*
 * @test
 * @summary JLS 9.4.1.3: when an interface inherits several abstract methods
 *          with override-equivalent signatures, one of them must be
 *          return-type-substitutable for every other, or a compile-time error
 *          occurs.
 * @compile/fail/ref=InterfaceInheritAbstractIncompatibleReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceInheritAbstractIncompatibleReturn.java
 */

interface X {
    long m();
}

interface Y {
    int m();
}

interface Z extends X, Y {}   // error: neither long nor int is substitutable for the other
