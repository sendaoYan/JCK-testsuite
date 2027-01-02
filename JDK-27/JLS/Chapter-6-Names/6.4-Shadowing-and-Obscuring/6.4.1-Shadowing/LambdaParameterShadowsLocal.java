/*
 * @test
 * @summary JLS 6.4: lambda expressions use the local strategy for names, so a
 *          lambda parameter may not shadow a local variable declared in the
 *          enclosing method.
 * @compile/fail/ref=LambdaParameterShadowsLocal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaParameterShadowsLocal.java
 */

class LambdaParameterShadowsLocal {
    void m() {
        int x = 1;
        Runnable r = x -> {};   // error: variable x is already defined
    }
}
