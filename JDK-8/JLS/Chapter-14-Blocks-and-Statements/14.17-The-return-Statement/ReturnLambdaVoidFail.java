/*
 * @test
 * @summary JLS 14.17 / 15.27.2 (Java SE 8): a return statement with an
 *          Expression in a lambda body must be assignable to the lambda's
 *          result type; Supplier<Void> has result type Void, so returning an
 *          int is a compile-time error.
 * @compile/fail/ref=ReturnLambdaVoidFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnLambdaVoidFail.java
 */

import java.util.function.Supplier;

class ReturnLambdaVoidFail {
    Supplier<Void> s = () -> { return 1; };   // error: int cannot be converted to Void
}
