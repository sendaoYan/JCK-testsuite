/*
 * @test
 * @summary JLS 15.27.4 (Java SE 8): if the erasure of the type of a method
 *          being overridden differs from the erasure of the function type of
 *          the targeted functional interface, the lambda body is preceded by
 *          a check that each argument is an instance of the erasure of the
 *          parameter type; otherwise ClassCastException is thrown before the
 *          body is evaluated.
 * @run main LambdaErasureCheckBeforeBody
 */

interface F<T> {
    void f(T t);
}

public class LambdaErasureCheckBeforeBody {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean executed;

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        F raw = (F) (F<String>) (x -> { executed = true; });
        try {
            raw.f(Integer.valueOf(1));
            check(false, "mismatched argument unexpectedly succeeded");
        } catch (ClassCastException expected) {
            passed++;
        }
        check(!executed, "lambda body not evaluated after erasure check failure");

        raw.f("ok");
        check(executed, "matching String argument evaluates lambda body");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
