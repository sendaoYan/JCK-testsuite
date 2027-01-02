/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 8): for a method reference expression E::Id
 *          where E is a Primary expression, access to a protected instance
 *          method is permitted only if the type of E is the accessing subclass
 *          S or a subclass of S. Here S is MethodRefViaExpressionNegative, so
 *          neither Point nor the sibling subclass Point3d qualifies.
 * @compile Point.java Point3d.java Point4d.java
 * @compile/fail/ref=MethodRefViaExpressionNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodRefViaExpressionNegative.java
 */

package pmr2;

import java.util.function.Supplier;
import pmr1.Point;

class MethodRefViaExpressionNegative extends Point {
    void m(Point p, Point3d q) {
        Supplier<Integer> s1 = p::getX;   // type of E is Point
        Supplier<Integer> s2 = q::getX;   // type of E is Point3d, not S or a subclass of S
    }
}
