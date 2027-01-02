/*
 * @test
 * @summary JLS 15.13.1 (Java SE 8): C::size where C declares only instance
 *          methods size(), size(Object) and size(C): the second search (with
 *          no argument types after the receiver) selects size().  An inexact
 *          method reference to an overloaded static method resolves its
 *          compile-time declaration according to the targeted function type.
 * @run main MethodReferenceExactInexact
 */

interface MrefApply<T, R> {
    R apply(T t);
}

interface MrefStrFromInt {
    String apply(int i);
}

public class MethodReferenceExactInexact {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class C {
        int size() { return 0; }
        int size(Object a) { return 1; }
        int size(C arg) { return 2; }
    }

    static class O {
        static String f(int i) { return "int:" + i; }
        static String f(String s) { return "str:" + s; }
    }

    public static void main(String[] args) {
        MrefApply<C, Integer> ok = C::size;
        check(ok.apply(new C()) == 0, "C::size selects the no-arg instance method size()");

        MrefStrFromInt inexact = O::f;
        check("int:3".equals(inexact.apply(3)), "target type selects f(int)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
