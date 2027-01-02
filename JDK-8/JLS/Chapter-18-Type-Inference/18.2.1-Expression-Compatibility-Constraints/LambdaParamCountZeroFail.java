/*
 * @test
 * @summary JLS 18.2.1 (Java SE 8): a zero-parameter lambda is not compatible
 *          with the one-parameter function type of Function; the parameter
 *          count differs so the constraint reduces to false.
 * @compile/fail/ref=LambdaParamCountZeroFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaParamCountZeroFail.java
 */

import java.util.function.Function;

class LambdaParamCountZeroFail {
    void m() {
        Function<Integer, Integer> g = () -> { return 1; };   // error: incompatible parameter types
    }
}
