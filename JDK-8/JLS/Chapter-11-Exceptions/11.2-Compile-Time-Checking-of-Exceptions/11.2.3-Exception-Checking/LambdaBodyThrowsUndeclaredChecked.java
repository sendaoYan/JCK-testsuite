/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8): it is a compile-time error if a lambda body
 *          can throw a checked exception class not declared in the throws
 *          clause of the function type targeted by the lambda expression.
 * @compile/fail/ref=LambdaBodyThrowsUndeclaredChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBodyThrowsUndeclaredChecked.java
 */

import java.io.IOException;

class LambdaBodyThrowsUndeclaredChecked {
    void m() {
        Runnable r = () -> { throw new IOException(); };   // error: Runnable.run throws no checked exception
    }
}
