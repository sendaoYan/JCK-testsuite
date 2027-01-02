/*
 * @test
 * @summary JLS 15.27.1: it is a compile-time error for a lambda expression to declare two formal parameters with the same name.
 * @compile/fail/ref=LambdaDuplicateParameterName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaDuplicateParameterName.java
 */

import java.util.function.BiFunction;

class LambdaDuplicateParameterName {
    BiFunction<Integer, Integer, Integer> f = (Integer x, Integer x) -> 1;
}
