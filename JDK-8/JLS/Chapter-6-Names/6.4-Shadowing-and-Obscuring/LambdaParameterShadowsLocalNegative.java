/*
 * @test
 * @summary JLS 6.4 (Java SE 8): lambda parameters use the local strategy, so a
 *          lambda parameter may not shadow a local variable declared in the
 *          enclosing method (no special dispensation applies).
 * @compile/fail/ref=LambdaParameterShadowsLocalNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaParameterShadowsLocalNegative.java
 */

import java.util.function.Function;

class LambdaParameterShadowsLocalNegative {
    void m() {
        int x = 1;
        Function<Integer, Integer> f = (Integer x) -> x;   // error: variable x is already defined
    }
}
