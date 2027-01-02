/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 8): for a method reference expression T::Id
 *          where T is a ReferenceType, access to a protected instance method
 *          is permitted only if T is the accessing subclass S or a subclass of
 *          S; T = Point (the base class) is not permitted.
 * @compile Point.java
 * @compile/fail/ref=MethodRefViaBaseTypeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodRefViaBaseTypeNegative.java
 */

package pmr2;

import java.util.function.Function;
import pmr1.Point;

class MethodRefViaBaseTypeNegative extends Point {
    void m() {
        Function<Point, Integer> f = Point::getX;
    }
}
