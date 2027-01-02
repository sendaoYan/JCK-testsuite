/*
 * @test
 * @summary JLS 6.6.2.1 Example 6.6.2-1: a protected instance method may be
 *          invoked via a base-class reference from a subclass in another
 *          package only if the qualifying type is the subclass or a subclass
 *          of it; this.move(...) is allowed, p.move(...) with p of type Point
 *          is a compile-time error.
 * @compile Point.java
 * @compile/fail/ref=Point3d.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Point3d.java
 */

package threePoint;

import points.Point;

public class Point3d extends Point {
    protected int z;

    public void bad(Point p) {
        p.move(1, 1);   // error: cannot access protected method move via Point
    }

    public void ok() {
        this.move(1, 1);   // allowed: qualifying type is Point3d
    }
}
