/*
 * @test
 * @summary JLS 5.2 Example 5.2-3: assignment contexts do not allow arrays of
 *          different primitive component types to be assigned, nor an array to
 *          a wrapper type other than Object, nor a supertype array to a
 *          subtype array without a cast.
 * @compile/fail/ref=Example52ArrayAssignmentErrors.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example52ArrayAssignmentErrors.java
 */

class Point { int x, y; }
class Point3D extends Point { int z; }

class Example52ArrayAssignmentErrors {
    void m() {
        int[] a = new int[3];
        byte[] bs = new byte[4];
        a = bs;                       // error: byte[] cannot be converted to int[]

        long[] veclong = new long[100];
        Long l = veclong;             // error: long[] cannot be converted to Long
        short[] vecshort = veclong;   // error: long[] cannot be converted to short[]

        Point[] pvec = new Point[100];
        Point3D[] p3da = new Point3D[100];
        p3da = pvec;                  // error: Point[] cannot be converted to Point3D[]
    }
}
