/*
 * @test
 * @summary JLS 15.27.1 (Java SE 8): for an explicitly typed lambda expression
 *          the declared parameter types must be the same as (or compatible
 *          with) the parameter types of the targeted function type.
 * @compile/fail/ref=LambdaExplicitParamTypeMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaExplicitParamTypeMismatch.java
 */

import java.util.function.Function;

class LambdaExplicitParamTypeMismatch {
    Function<String, Integer> k = (Object o) -> 1;   // error: incompatible parameter types in lambda expression
}
