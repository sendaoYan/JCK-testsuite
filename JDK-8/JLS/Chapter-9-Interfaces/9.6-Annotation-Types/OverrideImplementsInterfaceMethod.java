/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): Override is legal on a class method that
 *          implements a method declared in a superinterface.
 * @run main OverrideImplementsInterfaceMethod
 */

public class OverrideImplementsInterfaceMethod {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I { int m(); }

    static class C implements I {
        @Override public int m() { return 42; }
    }

    public static void main(String[] args) {
        I i = new C();
        check(i.m() == 42, "@Override on implementing method compiles and dispatches");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
