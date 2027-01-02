/*
 * @test
 * @summary JLS 6.6.1 Example 6.6-4 (Java SE 8): a package-access method of a
 *          public class is not accessible from a subclass in another package,
 *          so super.move(dx, dy) is a compile-time error.
 * @compile Point.java PlusPoint.java
 * @compile/fail/ref=SuperMoveCallNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperMoveCallNegative.java
 */

package mpnt;

class SuperMoveCallNegative extends pnt.Point {
    public void move(int dx, int dy) {
        super.move(dx, dy);
    }
}
