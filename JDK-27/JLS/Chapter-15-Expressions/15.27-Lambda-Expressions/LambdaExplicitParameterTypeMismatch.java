/*
 * @test
 * @summary JLS 15.27.3: the formal parameter types of an explicitly typed
 *          lambda must be exactly the same as the parameter types of the
 *          function type of the target type; otherwise a compile-time error
 *          occurs.
 * @compile/fail/ref=LambdaExplicitParameterTypeMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaExplicitParameterTypeMismatch.java
 */

import java.util.function.Function;

class LambdaExplicitParameterTypeMismatch {
    Function<String, Integer> f = (Object s) -> 1;
}
