/*
 * @test
 * @summary JLS 9.6.4.9: a sealed interface with a single abstract method is not
 *          a functional interface and cannot be the target type of a lambda
 *          expression.
 * @compile/fail/ref=FunctionalInterfaceSealedNotLambdaTarget.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceSealedNotLambdaTarget.java
 */

sealed interface S permits A {}

final class A implements S {
    public void m() {}
}

class FunctionalInterfaceSealedNotLambdaTarget {
    S x = () -> {};   // error: sealed interface is not a functional interface
}
