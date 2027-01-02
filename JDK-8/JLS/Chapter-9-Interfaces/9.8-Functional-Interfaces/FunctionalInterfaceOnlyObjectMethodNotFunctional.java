/*
 * @test
 * @summary JLS 9.8 (Example 9.8-1): an interface declaring only
 *          boolean equals(Object) declares nothing that is not already a public
 *          method of Object, so it is not a functional interface and cannot be
 *          the target type of a lambda expression.
 * @compile/fail/ref=FunctionalInterfaceOnlyObjectMethodNotFunctional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceOnlyObjectMethodNotFunctional.java
 */

interface NonFunc {
    boolean equals(Object obj);
}

class FunctionalInterfaceOnlyObjectMethodNotFunctional {
    NonFunc f = () -> true;   // error: NonFunc is not a functional interface
}
