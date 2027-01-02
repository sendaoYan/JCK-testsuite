/*
 * @test
 * @summary JLS 15.27.1 (Java SE 8): "It is a compile-time error for a lambda
 *          expression to declare two formal parameters with the same name."
 * @compile/fail/ref=LambdaDuplicateParamName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaDuplicateParamName.java
 */

import java.util.function.BiFunction;

class LambdaDuplicateParamName {
    BiFunction<Integer, Integer, Integer> f = (x, x) -> x;   // error: variable x is already defined
}
