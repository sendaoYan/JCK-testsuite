/*
 * @test
 * @summary JLS 15.27 (Java SE 8): "(x, final y) -> x+y  // Illegal: no
 *          modifiers with inferred types" - only parameters with declared
 *          types can have modifiers (15.27.1).
 * @compile/fail/ref=LambdaFinalInferredParam.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaFinalInferredParam.java
 */

import java.util.function.BiFunction;

class LambdaFinalInferredParam {
    BiFunction<Integer, Integer, Integer> h = (x, final y) -> x + y;   // error: expected identifier
}
