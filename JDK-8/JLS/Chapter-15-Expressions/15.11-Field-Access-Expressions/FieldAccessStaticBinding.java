/*
 * @test
 * @summary JLS 15.11.1 (Java SE 8): Example 15.11.1-1 - "only the type of the
 *          Primary expression, not the class of the actual object referred
 *          to at run time, is used in determining which field to use", while
 *          instance method invocation uses dynamic dispatch (Test2).
 * @run main FieldAccessStaticBinding
 */

public class FieldAccessStaticBinding {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class S {
        int x = 0;
        int z() { return x; }
    }

    static class T extends S {
        int x = 1;
        int z() { return x; }
    }

    public static void main(String[] args) {
        T t = new T();
        check(t.x == 1, "t.x uses T.x");
        check(t.z() == 1, "t.z() invokes T.z()");

        S s = new S();
        check(s.x == 0, "s.x uses S.x");
        check(s.z() == 0, "s.z() invokes S.z()");

        s = t;
        check(s.x == 0, "s.x uses the declared type S even when s holds a T");
        check(s.z() == 1, "s.z() dynamically dispatches to T.z()");
        check(((T) s).x == 1, "cast to T selects T.x");

        T t2 = new T();
        t2.x = 5;
        check(t2.x == 5, "T.x assignment");
        check(((S) t2).x == 0, "S.x remains independent of T.x");
        check(t2.z() == 5, "T.z() reads T.x");
        check(((S) t2).z() == 5, "S.z() is overridden by T.z(), which reads T.x");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
