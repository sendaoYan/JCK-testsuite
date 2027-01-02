/*
 * @test
 * @summary JLS 18.2.5: a lambda argument's checked exceptions constrain the
 *          inference variable in the function type's throws clause; with n > 0
 *          the thrown exception must be a subtype of the throws type variable,
 *          while a lambda that throws nothing imposes no such requirement.
 * @run main CheckedExceptionConstraints
 */

import java.io.IOException;

public class CheckedExceptionConstraints {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Th<X extends Exception> { void run() throws X; }

    static <X extends Exception> void m(Th<X> t) throws X { t.run(); }

    static boolean ran;

    static void caller() throws IOException {
        m(() -> { throw new IOException("boom"); });
    }

    static void callerNoThrow() {
        m(() -> { ran = true; });
    }

    public static void main(String[] args) {
        try {
            caller();
            throw new AssertionError("expected IOException");
        } catch (IOException e) {
            check("boom".equals(e.getMessage()),
                  "thrown IOException propagates through inferred X");
        }
        callerNoThrow();
        check(ran, "no-throw lambda infers an unchecked exception type and runs");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
