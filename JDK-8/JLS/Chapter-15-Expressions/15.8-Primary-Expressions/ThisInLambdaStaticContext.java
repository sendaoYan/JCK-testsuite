/*
 * @test
 * @summary JLS 15.8.3 (Java SE 8): the keyword this may be used in a lambda
 *          expression only if it is allowed in the context in which the lambda
 *          appears.  In a static method this is not allowed, so a lambda body
 *          in static context referring to this is a compile-time error.
 * @compile/fail/ref=ThisInLambdaStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThisInLambdaStaticContext.java
 */

class ThisInLambdaStaticContext {
    static void m() {
        Runnable r = () -> System.out.println(this);
    }
}
