/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error if a formal parameter that is declared final is assigned to within the body of the lambda expression.
 * @compile/fail/ref=LambdaAssignFinalParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaAssignFinalParameter.java
 */

import java.util.function.Function;

class LambdaAssignFinalParameter {
    Function<Integer, Integer> f = (final Integer x) -> { x = 1; return x; };
}
