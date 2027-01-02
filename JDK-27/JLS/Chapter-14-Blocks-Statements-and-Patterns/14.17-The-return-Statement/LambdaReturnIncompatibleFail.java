/*
 * @test
 * @summary JLS 14.17: the return target of a return statement with a value may
 *          be a lambda expression, and a value may not be returned from a
 *          void-compatible lambda.
 * @compile/fail/ref=LambdaReturnIncompatibleFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaReturnIncompatibleFail.java
 */

class LambdaReturnIncompatibleFail {
    Runnable r = () -> { return 1; };
}
