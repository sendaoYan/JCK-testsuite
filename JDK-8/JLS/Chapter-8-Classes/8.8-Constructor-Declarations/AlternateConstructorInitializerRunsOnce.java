/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): an alternate constructor invocation does not
 *          perform the implicit execution of instance variable initializers and
 *          instance initializers; they run only once, for the constructor that
 *          invokes the superclass constructor.
 * @run main AlternateConstructorInitializerRunsOnce
 */

public class AlternateConstructorInitializerRunsOnce {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int initCount;

    static class A {
        { initCount++; }
        A() { this(1); }
        A(int x) {}
    }

    static class Chain {
        { initCount += 100; }
        Chain() { this(1); }
        Chain(int x) { this(x, 2); }
        Chain(int x, int y) {}
    }

    public static void main(String[] args) {
        initCount = 0;
        new A();
        check(initCount == 1, "instance initializer runs once through this() chain");

        initCount = 0;
        new A(1);
        check(initCount == 1, "instance initializer runs once for direct super-invoking constructor");

        initCount = 0;
        new Chain();
        check(initCount == 100, "multi-step this() chain runs instance initializer exactly once");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
