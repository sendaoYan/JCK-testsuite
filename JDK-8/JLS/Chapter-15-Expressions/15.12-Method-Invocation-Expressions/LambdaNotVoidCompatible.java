/*
 * @test
 * @summary JLS 15.12.2.1 (Java SE 8): a lambda expression is potentially
 *          compatible with a functional interface type only if the shape
 *          fits: for a void-returning function type the body must be a
 *          statement expression or a void-compatible block; an expression of
 *          type int is not void-compatible.
 * @compile/fail/ref=LambdaNotVoidCompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaNotVoidCompatible.java
 */

interface VoidFn {
    void f();
}

class LambdaNotVoidCompatible {
    VoidFn f = () -> 1;   // error: bad return type in lambda expression: int cannot be converted to void
}
