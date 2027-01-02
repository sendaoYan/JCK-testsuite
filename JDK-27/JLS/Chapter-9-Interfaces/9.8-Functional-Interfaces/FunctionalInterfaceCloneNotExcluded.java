/*
 * @test
 * @summary JLS 9.8 (Example 9.8-1): non-public methods of Object such as clone()
 *          are not excluded from the functional interface definition, so an
 *          interface declaring int m() and Object clone() is not functional
 *          and cannot be the target type of a lambda.
 * @compile/fail/ref=FunctionalInterfaceCloneNotExcluded.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceCloneNotExcluded.java
 */

interface Foo {
    int m();
    Object clone();
}

class FunctionalInterfaceCloneNotExcluded {
    Foo f = () -> 1;   // error: Foo is not a functional interface
}
