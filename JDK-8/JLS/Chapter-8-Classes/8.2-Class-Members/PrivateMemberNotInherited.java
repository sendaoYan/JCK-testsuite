/*
 * @test
 * @summary JLS 8.2 (Java SE 8): members of a class that are declared private are not
 *          inherited by subclasses.
 * @compile/fail/ref=PrivateMemberNotInherited.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrivateMemberNotInherited.java
 */

class Point {
    private static int totalMoves;
    private void reset() {}
}

class Point3d extends Point {
    int z;
    void move() {
        totalMoves++;   // error: totalMoves has private access in Point
        reset();        // error: reset() has private access in Point
    }
}
