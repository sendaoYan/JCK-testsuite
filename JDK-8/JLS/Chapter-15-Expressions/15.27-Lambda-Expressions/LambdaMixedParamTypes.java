/*
 * @test
 * @summary JLS 15.27 (Java SE 8): "(x, int y) -> x+y  // Illegal: can't mix
 *          inferred and declared types" - declared and inferred parameter
 *          styles cannot be mixed (15.27.1).
 * @compile/fail/ref=LambdaMixedParamTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaMixedParamTypes.java
 */

import java.util.function.BiFunction;

class LambdaMixedParamTypes {
    BiFunction<Integer, Integer, Integer> g = (x, int y) -> x + y;   // error: expected identifier
}
