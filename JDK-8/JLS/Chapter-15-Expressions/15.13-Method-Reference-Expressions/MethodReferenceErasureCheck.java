/*
 * @test
 * @summary JLS 15.13.3 (Java SE 8): if the erasure of the type of a method
 *          being overridden differs from the erasure of the function type of
 *          the targeted functional interface, the invocation method checks
 *          each argument before invoking the referenced method; a mismatched
 *          argument throws ClassCastException before the method is called.
 * @run main MethodReferenceErasureCheck
 */

interface F<T> {
    void f(T t);
}

public class MethodReferenceErasureCheck {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Impl {
        static boolean called;
        static void take(String s) { called = true; }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        F<String> fs = Impl::take;
        fs.f("ok");
        check(Impl.called, "matching String argument invokes referenced method");
        Impl.called = false;

        F raw = (F) (F<String>) fs;
        try {
            raw.f(Integer.valueOf(1));
            check(false, "mismatched argument unexpectedly succeeded");
        } catch (ClassCastException expected) {
            passed++;
        }
        check(!Impl.called, "referenced method not invoked after erasure check failure");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
