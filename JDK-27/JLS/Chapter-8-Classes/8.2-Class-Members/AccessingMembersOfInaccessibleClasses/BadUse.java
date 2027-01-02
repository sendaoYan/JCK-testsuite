/*
 * @test
 * @summary JLS 8.2 (Example 8.2-5): a non-public class in another package cannot
 *          be referred to by name from a third package, even though instances
 *          of it are available through a public supertype.
 * @compile/fail/ref=BadUse.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US points/Point.java morePoints/Point3d.java morePoints/OnePoint.java BadUse.java
 */
package third;

public class BadUse {
    morePoints.Point3d p;   // error: Point3d is not public in morePoints
}
