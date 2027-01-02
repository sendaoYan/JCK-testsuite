/*
 * @test
 * @summary JLS 5.2 Example 5.2-2: assignment contexts do not allow narrowing
 *          reference conversions, so assigning a Point to a Point3D variable
 *          requires a cast and is a compile-time error without one.
 * @compile/fail/ref=Example52ReferenceAssignmentError.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example52ReferenceAssignmentError.java
 */

class Point { int x, y; }
class Point3D extends Point { int z; }

class Example52ReferenceAssignmentError {
    void m() {
        Point p = new Point();
        Point3D p3d = p;   // error: Point cannot be converted to Point3D
    }
}
