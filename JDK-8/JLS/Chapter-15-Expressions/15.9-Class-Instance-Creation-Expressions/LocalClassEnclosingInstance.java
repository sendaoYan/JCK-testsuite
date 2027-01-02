/*
 * @test
 * @summary JLS 15.9.2 (Java SE 8): a local class declared in a static context
 *          has no immediately enclosing instance; an inner member class
 *          created with a qualified expression (or an anonymous subclass of
 *          it) takes its immediately enclosing instance from the primary.
 * @run main LocalClassEnclosingInstance
 */

public class LocalClassEnclosingInstance {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int v = 5;

    static Object makeLocalInStaticContext() {
        class L { }
        return new L();
    }

    class In {
        class M {
            int outerVal() { return LocalClassEnclosingInstance.this.v; }
        }
    }

    void test() {
        In in = new In();
        In.M m2 = in.new M();
        check(m2.outerVal() == 5, "qualified creation binds enclosing instance from primary");
        In.M m3 = in.new M() { };
        check(m3.outerVal() == 5, "anonymous subclass of inner class takes enclosing instance from primary");
    }

    public static void main(String[] args) {
        Object o = makeLocalInStaticContext();
        check(o != null && o.getClass().getSimpleName().equals("L"),
                "local class in static context can be instantiated");
        new LocalClassEnclosingInstance().test();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
