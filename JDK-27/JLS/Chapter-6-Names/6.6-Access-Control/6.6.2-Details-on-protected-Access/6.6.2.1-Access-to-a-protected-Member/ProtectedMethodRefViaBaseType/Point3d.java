/*
 * @test
 * @summary JLS 6.6.2.1 Example 6.6.2-1: a protected instance method reference
 *          via a base-class expression name from a subclass in another package
 *          requires the qualifying type to be the subclass or a subclass of it;
 *          p::move with p of type Point is a compile-time error.
 * @compile Point.java
 * @compile/fail/ref=Point3d.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Point3d.java
 */

package threePoint;

import points.Point;

public class Point3d extends Point {
    interface Mover { void move(int dx, int dy); }

    public void bad(Point p) {
        Mover m = p::move;   // error: protected move not accessible via Point
    }

    public void ok() {
        Mover m = this::move;   // allowed: qualifying type is Point3d
    }
}
