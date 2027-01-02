/*
 * @test
 * @summary JLS 9.8 (Example 9.8-1): non-public methods of Object such as clone()
 *          are not excluded from the functional interface definition, so an
 *          interface declaring int m() and Object clone() has two abstract
 *          methods and is not functional.
 * @compile/fail/ref=FunctionalInterfaceCloneNotExcluded.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceCloneNotExcluded.java
 */

interface FooClone {
    int m();
    Object clone();
}

class FunctionalInterfaceCloneNotExcluded {
    FooClone f = () -> 1;   // error: FooClone is not a functional interface
}
