/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error if a lambda expression declares a formal parameter with a declared type and a formal parameter with an inferred type.
 * @compile/fail/ref=LambdaMixedParameterTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaMixedParameterTypes.java
 */

import java.util.function.BiFunction;

class LambdaMixedParameterTypes {
    BiFunction<Integer, Integer, Integer> f = (x, int y) -> 1;
}
