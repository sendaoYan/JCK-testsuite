/*
 * @test
 * @summary JLS 16.6: a variable V is definitely assigned before an anonymous
 *          class declaration within the scope of V iff V is definitely assigned
 *          after the class instance creation expression that declares the
 *          anonymous class; a local assigned in the creation expression's
 *          argument is therefore definitely assigned inside the anonymous class
 *          body.
 * @run main AnonymousClassDA
 */

public class AnonymousClassDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Box {
        final int v;
        Box(int v) { this.v = v; }
        int read() { return v; }
    }

    public static void main(String[] args) {
        int x;
        Box b = new Box(x = 1) {
            @Override int read() { return x; }   // x is DA before the anonymous class declaration
        };
        check(x == 1, "x assigned in the class instance creation expression");
        check(b.read() == 1, "anonymous class body reads x definitely assigned by the creation expression");

        int y = 2;
        Runnable r = new Runnable() {
            public void run() {
                check(y == 2, "y is DA after the creation expression");
            }
        };
        r.run();

        System.out.println("PASS (" + passed + " assertions)");
    }
}
