/*
 * @test
 * @summary JLS 6.6.2.1 Example 6.6.2-1: the class in which the reference to a
 *          protected member occurs must be a subclass of the class declaring
 *          the member. In package points, Point.warp accesses a.z where z is a
 *          protected member of threePoint.Point3d, and Point is not a subclass
 *          of Point3d, so the access is a compile-time error.
 * @compile/fail/ref=Point.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Point.java Point3d.java
 */

package points;

public class Point {
    protected int x, y;

    void warp(threePoint.Point3d a) {
        if (a.z > 0)   // error: cannot access protected member z of Point3d
            a.delta(this);
    }
}
