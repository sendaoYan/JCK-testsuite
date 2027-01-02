/*
 * @test
 * @summary JLS 15.27.3 (Java SE 8): a lambda expression is congruent with a
 *          function type only if the function type has no type parameters.
 *          The function type of GF is <T>()T, so () -> null is a compile-time
 *          error.
 * @compile/fail/ref=LambdaGenericFunctionType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaGenericFunctionType.java
 */

class LambdaGenericFunctionType {
    interface GF { <T> T get(); }

    GF g = () -> null;
}
