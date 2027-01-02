/*
 * @test
 * @summary JLS 5.2 Example 5.2-3: assigning a Point to a component of a
 *          ColoredPoint[] (viewed through a Point[] reference) compiles because
 *          arrays are covariant, but throws ArrayStoreException at run time.
 * @run main Example52ArrayStoreException
 */

class Point { int x, y; }
class ColoredPoint extends Point { int color; }

public class Example52ArrayStoreException {
    public static void main(String[] args) {
        Point[] pvec = new ColoredPoint[100];
        ColoredPoint[] cpvec = new ColoredPoint[100];
        pvec = cpvec;              // okay: array covariance
        pvec[0] = new ColoredPoint();   // okay at compile time and run time
        try {
            pvec[1] = new Point();     // ArrayStoreException at run time
            throw new AssertionError("expected ArrayStoreException");
        } catch (ArrayStoreException expected) {
            // expected
        }
        System.out.println("PASS");
    }
}
