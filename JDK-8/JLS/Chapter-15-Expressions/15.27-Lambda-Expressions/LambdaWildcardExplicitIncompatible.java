/*
 * @test
 * @summary JLS 15.27.3 / 18.5.3 (Java SE 8): for an explicitly typed lambda
 *          targeting a wildcard-parameterized functional interface, the
 *          inferred ground target type must be a subtype of the target type.
 *          Function<Number, ? extends Integer> is not a subtype of
 *          Function<? super String, ? extends Integer>, so (Number n) is a
 *          compile-time error.
 * @compile/fail/ref=LambdaWildcardExplicitIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaWildcardExplicitIncompatible.java
 */

import java.util.function.Function;

class LambdaWildcardExplicitIncompatible {
    Function<? super String, ? extends Integer> f = (Number n) -> n.intValue();
}
