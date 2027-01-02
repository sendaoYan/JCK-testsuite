/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error if the LambdaParameterType of a formal parameter is var and the VariableDeclaratorId has one or more bracket pairs.
 * @compile/fail/ref=LambdaVarParameterWithBrackets.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaVarParameterWithBrackets.java
 */

import java.util.function.Function;

class LambdaVarParameterWithBrackets {
    Function<int[], Integer> f = (var x[]) -> 1;
}
