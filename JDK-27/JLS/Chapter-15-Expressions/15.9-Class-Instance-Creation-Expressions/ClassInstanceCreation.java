/*
 * @test
 * @summary JLS 15.9 / 15.9.4: a class instance creation expression allocates an
 *          object and invokes the chosen constructor; every time the expression
 *          is evaluated a fresh object is created, so the result denotes a
 *          reference to a distinct new object.
 * @run main ClassInstanceCreation
 */

public class ClassInstanceCreation {
    static class Point {
        int x, y;
        Point() { this(0, 0); }
        Point(int x, int y) { this.x = x; this.y = y; }
    }

    public static void main(String[] args) {
        Point p = new Point(3, 4);
        if (p.x != 3 || p.y != 4) throw new AssertionError("two-arg constructor");

        Point q = new Point();
        if (q.x != 0 || q.y != 0) throw new AssertionError("no-arg constructor");

        Object o = new Point(1, 2);
        if (!(o instanceof Point)) throw new AssertionError("creation expression result");

        // JLS 15.9.4: every evaluation creates a fresh object.
        Point r1 = new Point();
        Point r2 = new Point();
        if (r1 == r2) throw new AssertionError("distinct evaluations must create distinct objects");
        if (new Point(1, 2) == new Point(1, 2))
            throw new AssertionError("each evaluation of a creation expression is a fresh object");

        System.out.println("PASS");
    }
}
