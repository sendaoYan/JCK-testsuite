/*
 * @test
 * @summary JLS 11.2.1 (Java SE 8): a lambda expression can throw no exception
 *          classes; the checked IOException thrown by its body is checked
 *          against the throws clause of the targeted function type (F.f), so
 *          passing the lambda to m(F) requires no throws declaration on m.
 * @run main LambdaExpressionThrowsNone
 */

import java.io.IOException;

public class LambdaExpressionThrowsNone {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface F {
        void f() throws IOException;
    }

    F held;

    void m(F f) {
        held = f;
    }

    public static void main(String[] args) {
        LambdaExpressionThrowsNone t = new LambdaExpressionThrowsNone();
        t.m(() -> { throw new IOException("from lambda"); });
        boolean threw = false;
        try {
            t.held.f();
        } catch (IOException expected) {
            threw = true;
            check("from lambda".equals(expected.getMessage()), "lambda body exception propagated");
        }
        check(threw, "lambda body threw IOException at run time");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
