/*
 * @test
 * @summary JLS 15.27.2: it is a compile-time error if a block lambda body is
 *          neither void-compatible (it has a value return) nor value-compatible
 *          (it can complete normally).
 * @compile/fail/ref=LambdaBlockNeitherVoidNorValueCompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBlockNeitherVoidNorValueCompatible.java
 */

class LambdaBlockNeitherVoidNorValueCompatible {
    Runnable r = () -> { if (true) return "done"; System.out.println(); };
}
