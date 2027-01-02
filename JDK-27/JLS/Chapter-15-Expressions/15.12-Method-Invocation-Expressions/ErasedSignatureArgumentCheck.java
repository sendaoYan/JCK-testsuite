/*
 * @test
 * @summary JLS 15.12.4.5: if the erasure of the type of the method being
 *          invoked differs in its signature from the compile-time declaration,
 *          each argument is checked to be an instance of the erasure of the
 *          parameter type before the method body executes; otherwise a
 *          ClassCastException is thrown and the body is not executed.
 * @run main ErasedSignatureArgumentCheck
 */

public class ErasedSignatureArgumentCheck {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static abstract class C<T> {
        boolean hit;
        abstract T id(T x);
    }

    static class D extends C<String> {
        @Override
        String id(String x) {
            hit = true;
            return x;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        C c = new D();
        D d = (D) c;
        check("s".equals(c.id("s")) && d.hit, "matching argument executes the body");

        d.hit = false;
        try {
            c.id(new Object());
            throw new AssertionError("expected ClassCastException");
        } catch (ClassCastException e) {
            check(!d.hit, "argument check fails before the method body executes");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
