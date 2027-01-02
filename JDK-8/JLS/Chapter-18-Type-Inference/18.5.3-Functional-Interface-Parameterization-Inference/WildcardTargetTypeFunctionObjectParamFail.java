/*
 * @test
 * @summary JLS 18.5.3 (Java SE 8): the inferred parameterization F<A'1,...,A'm>
 *          must be a subtype of the target type F<A1,...,Am>; for
 *          Function<? extends Number, String>, an explicit (Object) parameter
 *          derives Function<Object, String>, which is not a subtype, so a
 *          compile-time error occurs.
 * @compile/fail/ref=WildcardTargetTypeFunctionObjectParamFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTargetTypeFunctionObjectParamFail.java
 */

import java.util.function.Function;

class WildcardTargetTypeFunctionObjectParamFail {
    void m() {
        Function<? extends Number, String> f = (Object o) -> "x" + o;   // error: not a subtype
    }
}
