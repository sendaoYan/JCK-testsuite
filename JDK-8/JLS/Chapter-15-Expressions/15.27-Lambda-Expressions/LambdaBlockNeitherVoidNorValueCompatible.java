/*
 * @test
 * @summary JLS 15.27.2 (Java SE 8): a block lambda body is neither void-compatible
 *          (it has a return statement with an expression) nor value-compatible
 *          (it can complete normally); this is a compile-time error.
 * @compile/fail/ref=LambdaBlockNeitherVoidNorValueCompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBlockNeitherVoidNorValueCompatible.java
 */

import java.util.function.Supplier;

class LambdaBlockNeitherVoidNorValueCompatible {
    Supplier<String> s = () -> { if (true) return "a"; System.out.println(); };
}
