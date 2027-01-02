/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 8): for a method invocation expression
 *          E.Id(...) where E is a Primary expression, access to a protected
 *          instance method is permitted only if the type of E is the accessing
 *          subclass S or a subclass of S; E of type Point is not permitted.
 * @compile Point.java
 * @compile/fail/ref=MethodInvocationViaBaseTypeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodInvocationViaBaseTypeNegative.java
 */

package pmr2;

import pmr1.Point;

class MethodInvocationViaBaseTypeNegative extends Point {
    void m(Point p) {
        int v = p.getX();
    }
}
