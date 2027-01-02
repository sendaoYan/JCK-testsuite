/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error if final appears more than once as a modifier for a lambda formal parameter declaration.
 * @compile/fail/ref=LambdaRepeatedFinalModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaRepeatedFinalModifier.java
 */

import java.util.function.Function;

class LambdaRepeatedFinalModifier {
    Function<Integer, Integer> f = (final final Integer x) -> 1;
}
