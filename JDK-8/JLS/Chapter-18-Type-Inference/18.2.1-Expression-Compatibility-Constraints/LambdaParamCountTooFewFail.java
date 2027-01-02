/*
 * @test
 * @summary JLS 18.2.1 (Java SE 8): when reducing <LambdaExpression -> T>, if
 *          the number of lambda parameters differs from the number of
 *          parameter types of the target function type, the constraint reduces
 *          to false; a one-parameter lambda is not compatible with the
 *          two-parameter BiFunction.
 * @compile/fail/ref=LambdaParamCountTooFewFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaParamCountTooFewFail.java
 */

import java.util.function.BiFunction;

class LambdaParamCountTooFewFail {
    void m() {
        BiFunction<Integer, Integer, Integer> f = (a) -> a;   // error: incompatible parameter types
    }
}
