/*
 * @test
 * @summary JLS 6.6.1 Example 6.6-4: a method with package access is not
 *          accessible (or inherited) in a subclass declared in another package,
 *          so super.move(dx, dy) in morepoints.PlusPoint is a compile-time error.
 * @compile/fail/ref=PlusPoint.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Point.java PlusPoint.java
 */

package points;

public class Point {
    public int x, y;
    void move(int dx, int dy) { x += dx; y += dy; }
    public void moveAlso(int dx, int dy) { move(dx, dy); }
}
