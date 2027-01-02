/*
 * @test
 * @summary JLS 9.4.2 (Java SE 8), Example 9.4.2-1: an interface may overload an
 *          abstract method; a non-abstract class implementing the interface
 *          provides all signatures and each overload is dispatched according
 *          to the compile-time argument types.
 * @run main RealPointInterfaceOverloads
 */

public class RealPointInterfaceOverloads {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface PointInterface {
        String move(int dx, int dy);
    }
    interface RealPointInterface extends PointInterface {
        String move(float dx, float dy);
        String move(double dx, double dy);
    }
    static class Impl implements RealPointInterface {
        public String move(int dx, int dy) { return "int"; }
        public String move(float dx, float dy) { return "float"; }
        public String move(double dx, double dy) { return "double"; }
    }

    public static void main(String[] args) {
        RealPointInterface r = new Impl();
        check(r.move(1, 2).equals("int"), "int overload dispatched");
        check(r.move(1.0f, 2.0f).equals("float"), "float overload dispatched");
        check(r.move(1.0, 2.0).equals("double"), "double overload dispatched");
        PointInterface p = r;
        check(p.move(1, 2).equals("int"), "inherited PointInterface method dispatched");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
