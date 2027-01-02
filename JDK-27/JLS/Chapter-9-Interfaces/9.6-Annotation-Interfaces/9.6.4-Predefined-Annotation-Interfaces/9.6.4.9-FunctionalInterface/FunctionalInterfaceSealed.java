/*
 * @test
 * @summary JLS 9.6.4.9: a functional interface is an interface that is not
 *          declared sealed; FunctionalInterface on a sealed interface with a
 *          single abstract method is a compile-time error.
 * @compile/fail/ref=FunctionalInterfaceSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceSealed.java
 */

@FunctionalInterface
sealed interface SF permits A {}

final class A implements SF {}
