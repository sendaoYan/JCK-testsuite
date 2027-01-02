/*
 * @test
 * @summary JLS 6.5.6.2 Example 6.5.6.2-1: the qualified name p.nPoints denotes the
 *          static field nPoints, not a method; invoking p.nPoints() is a
 *          compile-time error because Point has no method nPoints.
 * @compile/fail/ref=FieldNotMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FieldNotMethod.java
 */

class Point { int x; static int nPoints; }

class FieldNotMethod {
    void m() {
        Point p = new Point();
        p.nPoints();   // error: nPoints is not a method of Point
    }
}
