/*
 * @test
 * @summary JLS 18.2.5 (Java SE 8): when the function type's throws clause
 *          contains only proper types (n = 0), a checked exception thrown by
 *          the lambda body that is not a subtype of any declared type reduces
 *          the constraint to false, so the lambda is not compatible with the
 *          target type and a compile-time error occurs.
 * @compile/fail/ref=LambdaThrowsNotDeclaredByFunctionTypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaThrowsNotDeclaredByFunctionTypeFail.java
 */

import java.io.IOException;

class LambdaThrowsNotDeclaredByFunctionTypeFail {
    interface TaskE<E extends Exception> {
        void run() throws E;
    }

    void m() {
        TaskE<IOException> t = () -> { throw new Exception(); };   // error: Exception not declared
    }
}
