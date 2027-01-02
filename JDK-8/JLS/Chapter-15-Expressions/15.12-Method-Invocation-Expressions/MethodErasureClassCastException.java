/*
 * @test
 * @summary JLS 15.12.4.5 (Java SE 8): Example 15.12.4.5-1 - if the erasure of
 *          the type of the method being invoked differs in its signature
 *          from the erasure of the compile-time declaration, an argument
 *          value that is not an instance of the erasure of the formal
 *          parameter type causes a ClassCastException before the body is
 *          executed.
 * @run main MethodErasureClassCastException
 */

public class MethodErasureClassCastException {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static abstract class C<T> {
        abstract T id(T x);
    }

    static class D extends C<String> {
        boolean executed;
        String id(String x) { executed = true; return x; }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        D d = new D();
        check("ok".equals(d.id("ok")) && d.executed, "direct call works");

        C c = d;
        check("ok".equals(c.id("ok")), "bridge method forwards a String argument");
        d.executed = false;
        boolean caught = false;
        try {
            Object o = c.id(new Object());
            check(o == null, "unexpected result: " + o);
        } catch (ClassCastException e) {
            caught = true;
        }
        check(caught, "non-String argument through erased C.id throws ClassCastException");
        check(!d.executed, "D.id body was not executed before the ClassCastException");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
