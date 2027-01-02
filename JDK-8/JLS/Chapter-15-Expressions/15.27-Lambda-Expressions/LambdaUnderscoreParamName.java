/*
 * @test
 * @summary JLS 15.27.1 (Java SE 8): "It is a compile-time error if a lambda
 *          parameter has the name _ (that is, a single underscore
 *          character)."
 * @compile/fail/ref=LambdaUnderscoreParamName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaUnderscoreParamName.java
 */

import java.util.function.Function;

class LambdaUnderscoreParamName {
    Function<Integer, Integer> g = _ -> 1;   // error: '_' as an identifier is not allowed in a lambda parameter
}
