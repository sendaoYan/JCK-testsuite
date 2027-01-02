/*
 * @test
 * @summary JLS 18.2.5 (Java SE 8): when a lambda body throws IOException, the
 *          constraint Xi <: E infers E = IOException for the generic method's
 *          throws clause; a caller that neither catches nor declares
 *          IOException is a compile-time error.
 * @compile/fail/ref=CheckedExceptionLambdaUnreportedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CheckedExceptionLambdaUnreportedFail.java
 */

import java.io.IOException;

class CheckedExceptionLambdaUnreportedFail {
    interface TaskE<E extends Exception> {
        void run() throws E;
    }

    static <E extends Exception> void exec(TaskE<E> t) throws E {
        t.run();
    }

    void bad() {
        exec(() -> { throw new IOException(); });   // error: unreported exception IOException
    }
}
