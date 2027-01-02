/*
 * @test
 * @summary JLS 18.2.5 (Java SE 8): for a lambda expression targeting a
 *          functional interface with a throws clause mentioning a type
 *          variable (throws E), a checked exception thrown by the lambda body
 *          produces a constraint Xi <: E and the bound throws E, so E is
 *          inferred as the thrown exception type; a caller of the generic
 *          method must then catch or declare it.
 * @run main CheckedExceptionLambdaInference
 */

import java.io.IOException;

public class CheckedExceptionLambdaInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    interface TaskE<E extends Exception> {
        void run() throws E;
    }

    static <E extends Exception> void exec(TaskE<E> t) throws E {
        t.run();
    }

    // E is inferred as IOException; this method declares it.
    static void ok() throws IOException {
        exec(() -> { throw new IOException("from lambda"); });
    }

    static void noCheckedException() {
        exec(() -> { });   // E inferred as RuntimeException (throws E, bound Exception)
    }

    public static void main(String[] args) {
        boolean caught = false;
        try {
            ok();
        } catch (IOException e) {
            caught = "from lambda".equals(e.getMessage());
        }
        check(caught, "checked exception thrown by lambda propagates as IOException");

        final boolean[] ran = { false };
        noCheckedException();
        exec(() -> { ran[0] = true; });
        check(ran[0], "non-throwing lambda executes");

        // The same lambda shape with a checked exception caught at the call site.
        try {
            exec(() -> { throw new IOException("caught"); });
        } catch (IOException e) {
            caught = "caught".equals(e.getMessage());
        }
        check(caught, "checked exception inference with catch at call site");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
