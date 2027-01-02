/*
 * @test
 * @summary JLS 8.2 (Example 8.2-5): a public method of a package-private class
 *          can be invoked from a third package through a reference of the
 *          public superclass type; the public fields x and y of that object
 *          can also be accessed.
 * @compile points/Point.java morePoints/Point3d.java morePoints/OnePoint.java Use.java
 * @run main third.Use
 */
package third;

public class Use {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        points.Point p = morePoints.OnePoint.getOne();
        check(p != null, "got an instance of the package-private subclass");
        p.move(1, 2);
        check(p.x == 1 && p.y == 2, "public method and fields accessible via Point");
        check(p.getClass().getName().equals("morePoints.Point3d"),
              "object is a Point3d at run time");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
