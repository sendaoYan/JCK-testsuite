/*
 * @test
 * @summary JLS 9.4.2 (Example 9.4.2-1): methods of an interface may be overloaded
 *          with signatures that are not override-equivalent.
 * @run main InterfaceMethodOverloading
 */

interface PointInterface {
    void move(int dx, int dy);
}
interface RealPointInterface extends PointInterface {
    void move(float dx, float dy);
    void move(double dx, double dy);
}

public class InterfaceMethodOverloading {
    static int passed;
    static String lastMove;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Impl implements RealPointInterface {
        public void move(int dx, int dy) { lastMove = "int"; }
        public void move(float dx, float dy) { lastMove = "float"; }
        public void move(double dx, double dy) { lastMove = "double"; }
    }

    public static void main(String[] args) {
        RealPointInterface r = new Impl();
        // Overload resolution picks the most specific applicable signature.
        r.move(1, 2);          check("int".equals(lastMove), "int literals select move(int,int)");
        r.move(1.0f, 2.0f);    check("float".equals(lastMove), "float literals select move(float,float)");
        r.move(1.0, 2.0);      check("double".equals(lastMove), "double literals select move(double,double)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
