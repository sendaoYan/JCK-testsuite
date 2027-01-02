/*
 * @test
 * @summary JLS 5.2 Examples 5.2-1/5.2-2/5.2-3 (Java SE 8): assignments that
 *          are not permitted in an assignment context are compile-time errors:
 *          narrowing a supertype reference or array type, narrowing an array
 *          of a wider primitive component type, assigning an array to a
 *          non-Object class type, and narrowing short/char in either direction.
 * @compile/fail/ref=AssignmentExamplesNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssignmentExamplesNegative.java
 */

interface Colorable { void setColor(int color); }
class Point { int x, y; }
class Point3D extends Point { int z; }
class ColoredPoint extends Point implements Colorable {
    int color;
    public void setColor(int color) { this.color = color; }
}

class AssignmentExamplesNegative {
    void m() {
        // Example 5.2-2
        Point p = new Point();
        Point3D p3d = p;                        // p might not be a Point3D
        int[] a = new int[3];
        byte[] b = new byte[4];
        a = b;                                  // different primitive array types
        Point3D[] p3da = new Point3D[3];
        Point[] pa = p3da;
        p3da = pa;                              // pa might not be a Point3D[]
        ColoredPoint cp = new ColoredPoint();
        Colorable c = cp;
        cp = p;                                 // p might not be a ColoredPoint
        c = p;                                  // p might not implement Colorable

        // Example 5.2-3
        long[] veclong = new long[100];
        Object o = veclong;
        Long l = veclong;                       // array can only widen to Object/Cloneable/Serializable
        short[] vecshort = veclong;             // different primitive array types
        Point[] pvec = new Point[100];
        ColoredPoint[] cpvec = new ColoredPoint[100];
        pvec = cpvec;
        cpvec = pvec;                           // pvec might not be a ColoredPoint[]

        // Example 5.2-1 (second program)
        short s = 123;
        char ch = s;                            // would require a cast
        s = ch;                                 // would require a cast
    }
}
