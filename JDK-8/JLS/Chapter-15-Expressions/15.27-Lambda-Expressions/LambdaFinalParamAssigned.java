/*
 * @test
 * @summary JLS 15.27.1 (Java SE 8): "It is a compile-time error if a formal
 *          parameter that is declared final is assigned to within the body
 *          of the lambda expression."
 * @compile/fail/ref=LambdaFinalParamAssigned.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaFinalParamAssigned.java
 */

import java.util.function.Function;

class LambdaFinalParamAssigned {
    Function<Integer, Integer> h = (final Integer x) -> { x = 2; return x; };   // error: final parameter x may not be assigned
}
