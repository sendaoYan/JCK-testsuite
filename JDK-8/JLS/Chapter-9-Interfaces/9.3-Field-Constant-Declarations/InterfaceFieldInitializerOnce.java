/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8): at run time, the initializer of an interface
 *          field is evaluated and the field assignment performed exactly once,
 *          when the interface is initialized.
 * @run main InterfaceFieldInitializerOnce
 */

public class InterfaceFieldInitializerOnce {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Counter {
        static int count;
        static int next() { return ++count; }
    }

    interface I {
        int X = Counter.next();
    }

    public static void main(String[] args) {
        check(Counter.count == 0, "initializer not evaluated before interface initialization");
        int a = I.X;
        check(Counter.count == 1, "initializer evaluated on first active use");
        int b = I.X;
        check(Counter.count == 1, "initializer not re-evaluated on later reads");
        check(a == 1 && b == 1, "field holds single evaluated value");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
